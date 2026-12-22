package br.com.lucksFinance.lucksFinance.model.dtos.periodDTO;

import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.summaryDTO.FinancialSummaryDTO;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.List;

public record PeriodResponseDTO(
        Integer id,
        Integer year,
        Integer month,
        Integer startDay,
        Integer endDay,
        Boolean fixed,
        LocalDate startDate,
        LocalDate endDate,
        FinancialSummaryDTO summary,
        List<InvoiceResponseDTO> invoices,
        List<BalanceResponseDTO> balances
) {
}
