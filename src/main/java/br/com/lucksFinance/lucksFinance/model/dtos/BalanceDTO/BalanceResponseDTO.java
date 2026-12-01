package br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BalanceResponseDTO(Integer id, BigDecimal value, LocalDate dayOfPayment) {
}
