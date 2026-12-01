package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.model.dtos.monthlyReportDTO.MonthlyReportResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import br.com.lucksFinance.lucksFinance.model.repo.BalanceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class MonthlyReportService {

    private final InvoiceRepository invoiceRepository;
    private final BalanceRepository balanceRepository;

    public MonthlyReportService(InvoiceRepository invoiceRepository, BalanceRepository balanceRepository) {
        this.invoiceRepository = invoiceRepository;
        this.balanceRepository = balanceRepository;
    }

    @Transactional(readOnly = true)
    public MonthlyReportResponseDTO getMonthlyReport(Integer year, Integer month, Integer userId) {
        YearMonth reference = FinanceCalculator.resolveMonth(year, month);
        LocalDate start = reference.atDay(1);
        LocalDate end = reference.atEndOfMonth();

        List<InvoiceEntity> invoices = invoiceRepository
                .findByUserIdAndDueDateBetweenOrderByDueDateAsc(userId, start, end);

        List<BalanceEntity> balances = balanceRepository
                .findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(userId, start, end);

        return new MonthlyReportResponseDTO(
                reference.getYear(),
                reference.getMonthValue(),
                FinanceCalculator.summarize(invoices, balances)
        );
    }
}
