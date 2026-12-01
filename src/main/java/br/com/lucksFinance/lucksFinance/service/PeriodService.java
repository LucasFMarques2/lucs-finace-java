package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.mappers.BalanceMapper;
import br.com.lucksFinance.lucksFinance.mappers.InvoiceMapper;
import br.com.lucksFinance.lucksFinance.mappers.PeriodMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import br.com.lucksFinance.lucksFinance.model.repo.BalanceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.PeriodRepository;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PeriodService {

    private final PeriodRepository periodRepository;
    private final PeriodMapper periodMapper;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;
    private final BalanceRepository balanceRepository;
    private final BalanceMapper balanceMapper;
    private final UserReposytory userReposytory;

    public PeriodService(PeriodRepository periodRepository,
                         PeriodMapper periodMapper,
                         InvoiceRepository invoiceRepository,
                         InvoiceMapper invoiceMapper,
                         BalanceRepository balanceRepository,
                         BalanceMapper balanceMapper,
                         UserReposytory userReposytory) {
        this.periodRepository = periodRepository;
        this.periodMapper = periodMapper;
        this.invoiceRepository = invoiceRepository;
        this.invoiceMapper = invoiceMapper;
        this.balanceRepository = balanceRepository;
        this.balanceMapper = balanceMapper;
        this.userReposytory = userReposytory;
    }

    @Transactional
    public PeriodResponseDTO newPeriod(PeriodRequestDTO data, Integer userId) {
        validate(data, userId, null);

        PeriodEntity period = periodMapper.toEntity(data);
        period.setUser(userReposytory.getReferenceById(userId));

        return buildResponse(periodRepository.save(period), userId);
    }

    @Transactional(readOnly = true)
    public List<PeriodResponseDTO> getPeriodsOfMonth(Integer year, Integer month, Integer userId) {
        YearMonth reference = FinanceCalculator.resolveMonth(year, month);

        List<PeriodEntity> periods = periodRepository
                .findByUserIdAndReferenceYearAndReferenceMonthOrderByStartDayAsc(
                        userId, reference.getYear(), reference.getMonthValue());

        if (periods.isEmpty()) {
            return List.of();
        }

        LocalDate start = reference.atDay(1);
        LocalDate end = reference.atEndOfMonth();

        List<InvoiceEntity> monthInvoices = invoiceRepository
                .findByUserIdAndDueDateBetweenOrderByDueDateAsc(userId, start, end);
        List<BalanceEntity> monthBalances = balanceRepository
                .findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(userId, start, end);

        return periods.stream()
                .map(period -> toResponse(period, monthInvoices, monthBalances))
                .toList();
    }

    @Transactional(readOnly = true)
    public PeriodResponseDTO getPeriodById(Integer id, Integer userId) {
        return buildResponse(findPeriod(id, userId), userId);
    }

    @Transactional
    public PeriodResponseDTO putPeriod(Integer id, PeriodRequestDTO data, Integer userId) {
        PeriodEntity period = findPeriod(id, userId);
        validate(data, userId, id);

        periodMapper.updatePeriod(data, period);

        return buildResponse(period, userId);
    }

    @Transactional
    public void deletePeriod(Integer id, Integer userId) {
        periodRepository.delete(findPeriod(id, userId));
    }

    private PeriodEntity findPeriod(Integer id, Integer userId) {
        return periodRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Período não encontrado"));
    }

    private void validate(PeriodRequestDTO data, Integer userId, Integer ignoreId) {
        YearMonth reference = YearMonth.of(data.year(), data.month());

        if (data.startDay() > data.endDay()) {
            throw new BusinessException("O dia inicial não pode ser maior que o dia final");
        }

        if (data.endDay() > reference.lengthOfMonth()) {
            throw new BusinessException(String.format(
                    "O mês %02d/%d tem só %d dias", data.month(), data.year(), reference.lengthOfMonth()));
        }

        int idToIgnore = ignoreId == null ? 0 : ignoreId;

        if (periodRepository.existsOverlap(userId, data.year(), data.month(),
                data.startDay(), data.endDay(), idToIgnore)) {
            throw new BusinessException("Esse período se sobrepõe a outro período já cadastrado neste mês");
        }
    }

    private PeriodResponseDTO buildResponse(PeriodEntity period, Integer userId) {
        LocalDate start = startDate(period);
        LocalDate end = endDate(period);

        List<InvoiceEntity> invoices = invoiceRepository
                .findByUserIdAndDueDateBetweenOrderByDueDateAsc(userId, start, end);
        List<BalanceEntity> balances = balanceRepository
                .findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(userId, start, end);

        return toResponse(period, invoices, balances);
    }

    private PeriodResponseDTO toResponse(PeriodEntity period,
                                         List<InvoiceEntity> candidateInvoices,
                                         List<BalanceEntity> candidateBalances) {
        LocalDate start = startDate(period);
        LocalDate end = endDate(period);

        List<InvoiceEntity> invoices = candidateInvoices.stream()
                .filter(invoice -> FinanceCalculator.isWithin(invoice.getDueDate(), start, end))
                .toList();

        List<BalanceEntity> balances = candidateBalances.stream()
                .filter(balance -> FinanceCalculator.isWithin(balance.getDayOfPayment(), start, end))
                .toList();

        return new PeriodResponseDTO(
                period.getId(),
                period.getReferenceYear(),
                period.getReferenceMonth(),
                period.getStartDay(),
                period.getEndDay(),
                start,
                end,
                FinanceCalculator.summarize(invoices, balances),
                invoiceMapper.toResponseList(invoices),
                balanceMapper.toResponseList(balances)
        );
    }

    private LocalDate startDate(PeriodEntity period) {
        return LocalDate.of(period.getReferenceYear(), period.getReferenceMonth(), period.getStartDay());
    }

    private LocalDate endDate(PeriodEntity period) {
        return LocalDate.of(period.getReferenceYear(), period.getReferenceMonth(), period.getEndDay());
    }
}
