package br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO;


import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoicePatchDTO(
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String name,
        @Positive BigDecimal value,
        LocalDate dueDate,
        @PositiveOrZero Integer numberInstallments,
        Boolean fixedInvoice,
        Boolean isPaid
        ) {
}
