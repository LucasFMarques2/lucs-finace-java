package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.model.dtos.summaryDTO.FinancialSummaryDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public final class FinanceCalculator {

    private FinanceCalculator() {
    }

    public static FinancialSummaryDTO summarize(List<InvoiceEntity> invoices, List<BalanceEntity> balances) {
        BigDecimal invoiceTotal = sum(invoices.stream().map(InvoiceEntity::getValue));

        BigDecimal totalOut = sum(invoices.stream()
                .filter(invoice -> Boolean.TRUE.equals(invoice.getIsPaid()))
                .map(InvoiceEntity::getValue));

        BigDecimal totalIn = sum(balances.stream().map(BalanceEntity::getValue));

        return new FinancialSummaryDTO(
                invoices.size(),
                invoiceTotal,
                balances.size(),
                totalIn,
                totalOut,
                totalIn,
                totalIn.subtract(totalOut)
        );
    }

    public static YearMonth resolveMonth(Integer year, Integer month) {
        if (year == null && month == null) {
            return YearMonth.now();
        }
        if (year == null || month == null) {
            throw new BusinessException("Informe o ano e o mês juntos");
        }
        if (month < 1 || month > 12) {
            throw new BusinessException("O mês deve ser entre 1 e 12");
        }
        return YearMonth.of(year, month);
    }

    public static boolean isWithin(LocalDate date, LocalDate start, LocalDate end) {
        return date != null && !date.isBefore(start) && !date.isAfter(end);
    }

    private static BigDecimal sum(Stream<BigDecimal> values) {
        return values.filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
