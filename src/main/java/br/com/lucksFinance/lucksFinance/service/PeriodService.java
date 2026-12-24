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
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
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
import java.util.Objects;

@Service
public class PeriodService {

    /** Uma conta só não pode encher o banco gratuito. */
    private static final int MAX_PERIODS = 300;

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
        YearMonth month = YearMonth.of(data.year(), data.month());
        boolean fixed = Boolean.TRUE.equals(data.fixed());
        List<PeriodEntity> all = periodRepository.findByUserId(userId);
        if (all.size() >= MAX_PERIODS) {
            throw new BusinessException("Você atingiu o limite de " + MAX_PERIODS + " períodos");
        }
        validate(data, fixed, null, all, null);

        PeriodEntity period = create(data, fixed, null, userReposytory.getReferenceById(userId));
        absorbRepeated(period, all);

        return buildResponse(period, month, userId);
    }

    @Transactional(readOnly = true)
    public List<PeriodResponseDTO> getPeriodsOfMonth(Integer year, Integer month, Integer userId) {
        YearMonth reference = FinanceCalculator.resolveMonth(year, month);

        List<PeriodEntity> periods = PeriodSchedule.visibleIn(periodRepository.findByUserId(userId), reference);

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
                .map(period -> toResponse(period, reference, monthInvoices, monthBalances))
                .toList();
    }

    @Transactional(readOnly = true)
    public PeriodResponseDTO getPeriodById(Integer id, Integer userId) {
        PeriodEntity period = findPeriod(id, userId);
        return buildResponse(period, PeriodSchedule.startMonth(period), userId);
    }

    /** Num período fixo, a mudança vale do mês informado em diante. Os meses anteriores não mudam. */
    @Transactional
    public PeriodResponseDTO putPeriod(Integer id, PeriodRequestDTO data, Integer userId) {
        PeriodEntity period = findPeriod(id, userId);
        YearMonth month = YearMonth.of(data.year(), data.month());
        requireActive(period, month);

        boolean fixed = data.fixed() == null ? period.isFixed() : data.fixed();
        LocalDate repeatUntil = period.getRepeatUntil();
        List<PeriodEntity> all = periodRepository.findByUserId(userId);
        validate(data, fixed, repeatUntil, all, id);

        if (period.isFixed() && PeriodSchedule.startMonth(period).isBefore(month)) {
            boolean unchanged = fixed && period.getStartDay().equals(data.startDay())
                    && PeriodSchedule.endDayIn(period, month) == data.endDay();
            if (!unchanged) {
                period.setRepeatUntil(month.minusMonths(1).atDay(1));
                period = create(data, fixed, repeatUntil, period.getUser());
            }
        } else {
            periodMapper.updatePeriod(data, period);
            applyRepetition(period, data, fixed, repeatUntil);
        }
        absorbRepeated(period, all);

        return buildResponse(period, month, userId);
    }

    /** Num período fixo, com o mês informado, ele some daquele mês em diante. Sem o mês, é apagado por inteiro. */
    @Transactional
    public void deletePeriod(Integer id, Integer year, Integer month, Integer userId) {
        PeriodEntity period = findPeriod(id, userId);

        if (period.isFixed() && (year != null || month != null)) {
            YearMonth reference = FinanceCalculator.resolveMonth(year, month);
            requireActive(period, reference);

            if (PeriodSchedule.startMonth(period).isBefore(reference)) {
                period.setRepeatUntil(reference.minusMonths(1).atDay(1));
                return;
            }
        }
        periodRepository.delete(period);
    }

    private PeriodEntity create(PeriodRequestDTO data, boolean fixed, LocalDate repeatUntil, UserEntity user) {
        PeriodEntity period = periodMapper.toEntity(data);
        period.setUser(user);
        applyRepetition(period, data, fixed, repeatUntil);
        return periodRepository.save(period);
    }

    private void applyRepetition(PeriodEntity period, PeriodRequestDTO data, boolean fixed, LocalDate repeatUntil) {
        period.setFixed(fixed);
        period.setRepeatUntil(fixed ? repeatUntil : null);
        period.setEndDay(PeriodSchedule.endDayToStore(data.endDay(), fixed, YearMonth.of(data.year(), data.month())));
    }

    /** Apaga os períodos avulsos dos meses seguintes que são iguais ao fixo: ele já cobre esses meses. */
    private void absorbRepeated(PeriodEntity fixed, List<PeriodEntity> all) {
        if (!fixed.isFixed()) return;

        List<PeriodEntity> repeated = all.stream()
                .filter(other -> !other.isFixed())
                .filter(other -> {
                    YearMonth month = PeriodSchedule.startMonth(other);
                    return month.isAfter(PeriodSchedule.startMonth(fixed))
                            && PeriodSchedule.isActive(fixed, month)
                            && other.getStartDay().equals(fixed.getStartDay())
                            && other.getEndDay() == PeriodSchedule.endDayIn(fixed, month);
                })
                .toList();
        if (!repeated.isEmpty()) periodRepository.deleteAll(repeated);
    }

    private PeriodEntity findPeriod(Integer id, Integer userId) {
        return periodRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Período não encontrado"));
    }

    private void requireActive(PeriodEntity period, YearMonth month) {
        if (period.isFixed() && !PeriodSchedule.isActive(period, month)) {
            throw new EntityNotFoundException("Período não encontrado neste mês");
        }
    }

    private void validate(PeriodRequestDTO data, boolean fixed, LocalDate repeatUntil,
                          List<PeriodEntity> all, Integer ignoreId) {
        YearMonth reference = YearMonth.of(data.year(), data.month());

        if (data.startDay() > data.endDay()) {
            throw new BusinessException("O dia inicial não pode ser maior que o dia final");
        }

        if (data.endDay() > reference.lengthOfMonth()) {
            throw new BusinessException(String.format(
                    "O mês %02d/%d tem só %d dias", data.month(), data.year(), reference.lengthOfMonth()));
        }

        List<PeriodEntity> others = all.stream()
                .filter(period -> !Objects.equals(period.getId(), ignoreId))
                .toList();

        if (PeriodSchedule.visibleIn(others, reference).stream()
                .anyMatch(period -> PeriodSchedule.overlaps(period, data.startDay(), data.endDay()))) {
            throw new BusinessException("Esse período se sobrepõe a outro período já cadastrado neste mês");
        }

        if (!fixed) return;

        int endDay = PeriodSchedule.endDayToStore(data.endDay(), true, reference);
        others.stream()
                .filter(PeriodEntity::isFixed)
                .filter(period -> PeriodSchedule.overlaps(period, data.startDay(), endDay))
                .filter(period -> period.getRepeatUntil() == null
                        || !YearMonth.from(period.getRepeatUntil()).isBefore(reference))
                .filter(period -> repeatUntil == null
                        || !PeriodSchedule.startMonth(period).isAfter(YearMonth.from(repeatUntil)))
                .findFirst()
                .ifPresent(period -> {
                    throw new BusinessException(String.format(
                            "Esse período se sobrepõe a um período fixo que começa em %02d/%d",
                            period.getReferenceMonth(), period.getReferenceYear()));
                });
    }

    private PeriodResponseDTO buildResponse(PeriodEntity period, YearMonth month, Integer userId) {
        LocalDate start = month.atDay(period.getStartDay());
        LocalDate end = month.atDay(PeriodSchedule.endDayIn(period, month));

        List<InvoiceEntity> invoices = invoiceRepository
                .findByUserIdAndDueDateBetweenOrderByDueDateAsc(userId, start, end);
        List<BalanceEntity> balances = balanceRepository
                .findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(userId, start, end);

        return toResponse(period, month, invoices, balances);
    }

    private PeriodResponseDTO toResponse(PeriodEntity period,
                                         YearMonth month,
                                         List<InvoiceEntity> candidateInvoices,
                                         List<BalanceEntity> candidateBalances) {
        LocalDate start = month.atDay(period.getStartDay());
        LocalDate end = month.atDay(PeriodSchedule.endDayIn(period, month));

        List<InvoiceEntity> invoices = candidateInvoices.stream()
                .filter(invoice -> FinanceCalculator.isWithin(invoice.getDueDate(), start, end))
                .toList();

        List<BalanceEntity> balances = candidateBalances.stream()
                .filter(balance -> FinanceCalculator.isWithin(balance.getDayOfPayment(), start, end))
                .toList();

        return new PeriodResponseDTO(
                period.getId(),
                month.getYear(),
                month.getMonthValue(),
                start.getDayOfMonth(),
                end.getDayOfMonth(),
                period.isFixed(),
                start,
                end,
                FinanceCalculator.summarize(invoices, balances),
                invoiceMapper.toResponseList(invoices),
                balanceMapper.toResponseList(balances)
        );
    }
}
