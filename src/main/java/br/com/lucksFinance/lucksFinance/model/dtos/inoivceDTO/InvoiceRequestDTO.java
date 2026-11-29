package br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceRequestDTO(
        Integer id,
        @NotBlank(message = "Nome é obrigatório")
        String name,
        @NotNull(message = "Valor da fautra é obrigatório ") @Positive(message = "Valor da fatura não pode ser menor que 0")
        BigDecimal value,
        @NotNull(message = "Data de vencimento é obrigatório")
        LocalDate dueDate,
        @PositiveOrZero(message = "Numero de parcelas não pode ser menor que 0")
        Integer numberInstallments,
        @NotNull Boolean fixedInvoice,
        @NotNull Boolean isPaid
        ) {}
