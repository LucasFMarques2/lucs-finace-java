package br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceResponseDTO(
        Integer id,
        String name,
        BigDecimal value,
        LocalDate dueDate,
        Integer numberInstallments,
        Boolean fixedInvoice,
        Boolean isPaid
) {}
