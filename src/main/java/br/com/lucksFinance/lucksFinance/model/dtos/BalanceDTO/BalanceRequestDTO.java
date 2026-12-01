package br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BalanceRequestDTO(
        Integer id,

        @NotNull(message = "O valor não pode ser vazio")
        @Positive(message = "O valor não pode ser menor que zero")
        BigDecimal value,

        @NotNull(message = "A data é obrigatória")
        @FutureOrPresent(message = "A data de pagamento não pode ser anteior a hoje")
        LocalDate dayOfPayment
        ) {
}
