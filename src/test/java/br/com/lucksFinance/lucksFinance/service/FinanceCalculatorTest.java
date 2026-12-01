package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.model.dtos.summaryDTO.FinancialSummaryDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static br.com.lucksFinance.lucksFinance.TestData.balance;
import static br.com.lucksFinance.lucksFinance.TestData.invoice;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FinanceCalculatorTest {

    @Nested
    @DisplayName("summarize")
    class Summarize {

        @Test
        @DisplayName("soma faturas, faturas pagas e pagamentos")
        void summarizesInvoicesAndBalances() {
            List<InvoiceEntity> invoices = List.of(
                    invoice("Aluguel", "1800.00", LocalDate.of(2026, 11, 5), true),
                    invoice("Internet", "120.00", LocalDate.of(2026, 11, 10), false),
                    invoice("Academia", "99.90", LocalDate.of(2026, 11, 20), true)
            );
            List<BalanceEntity> balances = List.of(
                    balance("4200.00", LocalDate.of(2026, 11, 5)),
                    balance("850.00", LocalDate.of(2026, 11, 20))
            );

            FinancialSummaryDTO summary = FinanceCalculator.summarize(invoices, balances);

            assertThat(summary.invoiceCount()).isEqualTo(3);
            assertThat(summary.invoiceTotal()).isEqualByComparingTo("2019.90");
            assertThat(summary.balanceCount()).isEqualTo(2);
            assertThat(summary.balanceTotal()).isEqualByComparingTo("5050.00");
            // saiu = só as pagas
            assertThat(summary.totalOut()).isEqualByComparingTo("1899.90");
            // entrou = pagamentos
            assertThat(summary.totalIn()).isEqualByComparingTo("5050.00");
            assertThat(summary.result()).isEqualByComparingTo("3150.10");
        }

        @Test
        @DisplayName("listas vazias resultam em zeros")
        void emptyListsReturnZero() {
            FinancialSummaryDTO summary = FinanceCalculator.summarize(List.of(), List.of());

            assertThat(summary.invoiceCount()).isZero();
            assertThat(summary.invoiceTotal()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(summary.result()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("isPaid nulo conta como não paga")
        void nullIsPaidCountsAsUnpaid() {
            InvoiceEntity invoice = invoice("Internet", "120.00", LocalDate.of(2026, 11, 10), false);
            invoice.setIsPaid(null);

            FinancialSummaryDTO summary = FinanceCalculator.summarize(List.of(invoice), List.of());

            assertThat(summary.totalOut()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(summary.invoiceTotal()).isEqualByComparingTo("120.00");
        }

        @Test
        @DisplayName("resultado fica negativo quando sai mais do que entra")
        void negativeResult() {
            FinancialSummaryDTO summary = FinanceCalculator.summarize(
                    List.of(invoice("Cartão", "3000.00", LocalDate.of(2026, 11, 15), true)),
                    List.of(balance("1000.00", LocalDate.of(2026, 11, 5)))
            );

            assertThat(summary.result()).isEqualByComparingTo("-2000.00");
        }
    }

    @Nested
    @DisplayName("resolveMonth")
    class ResolveMonth {

        @Test
        @DisplayName("sem ano e mês usa o mês atual")
        void noParamsReturnsCurrentMonth() {
            assertThat(FinanceCalculator.resolveMonth(null, null)).isEqualTo(YearMonth.now());
        }

        @Test
        @DisplayName("com ano e mês usa o informado")
        void returnsInformedMonth() {
            assertThat(FinanceCalculator.resolveMonth(2026, 12)).isEqualTo(YearMonth.of(2026, 12));
        }

        @Test
        @DisplayName("só o ano ou só o mês é erro")
        void onlyOneParamThrows() {
            assertThatThrownBy(() -> FinanceCalculator.resolveMonth(2026, null))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("ano e o mês juntos");

            assertThatThrownBy(() -> FinanceCalculator.resolveMonth(null, 12))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("mês fora de 1..12 é erro")
        void invalidMonthThrows() {
            assertThatThrownBy(() -> FinanceCalculator.resolveMonth(2026, 13))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("entre 1 e 12");

            assertThatThrownBy(() -> FinanceCalculator.resolveMonth(2026, 0))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("isWithin")
    class IsWithin {

        private final LocalDate start = LocalDate.of(2026, 11, 2);
        private final LocalDate end = LocalDate.of(2026, 11, 13);

        @Test
        @DisplayName("os dois extremos fazem parte do intervalo")
        void boundariesAreInclusive() {
            assertThat(FinanceCalculator.isWithin(start, start, end)).isTrue();
            assertThat(FinanceCalculator.isWithin(end, start, end)).isTrue();
        }

        @Test
        @DisplayName("fora do intervalo ou nulo retorna false")
        void outsideOrNull() {
            assertThat(FinanceCalculator.isWithin(LocalDate.of(2026, 11, 1), start, end)).isFalse();
            assertThat(FinanceCalculator.isWithin(LocalDate.of(2026, 11, 14), start, end)).isFalse();
            assertThat(FinanceCalculator.isWithin(null, start, end)).isFalse();
        }
    }
}
