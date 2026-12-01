package br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BalancePatchDTO(
        @Positive(message = "O valor deve ser maior que zero")
        BigDecimal value,

        @FutureOrPresent(message = "A data não pode ser alterior a data atual")
        LocalDate dayOfPayment
) {
}
