package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.model.dtos.monthlyReportDTO.MonthlyReportResponseDTO;
import br.com.lucksFinance.lucksFinance.model.repo.BalanceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static br.com.lucksFinance.lucksFinance.TestData.balance;
import static br.com.lucksFinance.lucksFinance.TestData.invoice;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MonthlyReportServiceTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private BalanceRepository balanceRepository;

    @InjectMocks
    private MonthlyReportService monthlyReportService;

    private static final Integer USER_ID = 1;

    @Test
    @DisplayName("monta o resumo do mês com faturas e pagamentos do usuário")
    void buildsMonthlyReport() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);

        when(invoiceRepository.findByUserIdAndDueDateBetweenOrderByDueDateAsc(USER_ID, start, end)).thenReturn(List.of(
                invoice("Aluguel", "1800.00", LocalDate.of(2026, 11, 5), true),
                invoice("Cartão", "950.40", LocalDate.of(2026, 11, 15), false)
        ));
        when(balanceRepository.findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(USER_ID, start, end)).thenReturn(List.of(
                balance("4200.00", LocalDate.of(2026, 11, 5))
        ));

        MonthlyReportResponseDTO report = monthlyReportService.getMonthlyReport(2026, 11, USER_ID);

        assertThat(report.year()).isEqualTo(2026);
        assertThat(report.month()).isEqualTo(11);
        assertThat(report.summary().invoiceCount()).isEqualTo(2);
        assertThat(report.summary().invoiceTotal()).isEqualByComparingTo("2750.40");
        assertThat(report.summary().totalOut()).isEqualByComparingTo("1800.00");
        assertThat(report.summary().totalIn()).isEqualByComparingTo("4200.00");
        assertThat(report.summary().result()).isEqualByComparingTo("2400.00");
    }

    @Test
    @DisplayName("sem ano e mês usa o mês atual inteiro (do dia 1 ao último dia)")
    void usesCurrentMonthByDefault() {
        YearMonth now = YearMonth.now();
        LocalDate start = now.atDay(1);
        LocalDate end = now.atEndOfMonth();

        when(invoiceRepository.findByUserIdAndDueDateBetweenOrderByDueDateAsc(USER_ID, start, end)).thenReturn(List.of());
        when(balanceRepository.findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(USER_ID, start, end)).thenReturn(List.of());

        MonthlyReportResponseDTO report = monthlyReportService.getMonthlyReport(null, null, USER_ID);

        assertThat(report.year()).isEqualTo(now.getYear());
        assertThat(report.month()).isEqualTo(now.getMonthValue());
        assertThat(report.summary().invoiceCount()).isZero();
        verify(invoiceRepository).findByUserIdAndDueDateBetweenOrderByDueDateAsc(USER_ID, start, end);
    }

    @Test
    @DisplayName("fevereiro de ano bissexto vai até o dia 29")
    void leapYearFebruary() {
        LocalDate start = LocalDate.of(2028, 2, 1);
        LocalDate end = LocalDate.of(2028, 2, 29);

        when(invoiceRepository.findByUserIdAndDueDateBetweenOrderByDueDateAsc(USER_ID, start, end)).thenReturn(List.of());
        when(balanceRepository.findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(USER_ID, start, end)).thenReturn(List.of());

        monthlyReportService.getMonthlyReport(2028, 2, USER_ID);

        verify(balanceRepository).findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(USER_ID, start, end);
    }

    @Test
    @DisplayName("mês inválido é recusado antes de consultar o banco")
    void invalidMonthDoesNotQuery() {
        assertThatThrownBy(() -> monthlyReportService.getMonthlyReport(2026, 13, USER_ID))
                .isInstanceOf(BusinessException.class);

        verifyNoInteractions(invoiceRepository, balanceRepository);
    }
}
