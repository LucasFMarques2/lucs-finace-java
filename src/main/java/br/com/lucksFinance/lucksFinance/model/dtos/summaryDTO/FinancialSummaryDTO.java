package br.com.lucksFinance.lucksFinance.model.dtos.summaryDTO;

import java.math.BigDecimal;

public record FinancialSummaryDTO(
        Integer invoiceCount,
        BigDecimal invoiceTotal,
        Integer balanceCount,
        BigDecimal balanceTotal,
        BigDecimal totalOut,
        BigDecimal totalIn,
        BigDecimal result
) {
}
