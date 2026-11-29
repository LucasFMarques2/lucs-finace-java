package br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoicePatchDTO(
        String name,
        @Positive BigDecimal value,
        LocalDate due,
        @PositiveOrZero Integer numberInstallments,
        Boolean fixedInvoice,
        Boolean isPaid
        ) {
}
