package br.com.lucksFinance.lucksFinance.model.dtos.monthlyReportDTO;

import br.com.lucksFinance.lucksFinance.model.dtos.summaryDTO.FinancialSummaryDTO;

public record MonthlyReportResponseDTO(
        Integer year,
        Integer month,
        FinancialSummaryDTO summary
) {
}
