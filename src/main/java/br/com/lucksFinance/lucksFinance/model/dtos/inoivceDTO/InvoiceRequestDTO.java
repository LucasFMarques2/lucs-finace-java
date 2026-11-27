package br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceRequestDTO(
        @NotBlank String name,
        @NotNull @Positive BigDecimal value,
        @NotNull LocalDate dueDate,
        @Positive Integer numberInstallments,
        @NotNull Boolean fixedInvoice,
        @NotNull Boolean isPaid
        ) {}
