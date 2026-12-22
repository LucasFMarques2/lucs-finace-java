package br.com.lucksFinance.lucksFinance.model.dtos.periodDTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PeriodRequestDTO(
        @NotNull(message = "O ano é obrigatório")
        @Min(value = 2026, message = "Ano inválido")
        @Max(value = 2100, message = "Ano inválido")
        Integer year,

        @NotNull(message = "O mês é obrigatório")
        @Min(value = 1, message = "O mês deve ser entre 1 e 12")
        @Max(value = 12, message = "O mês deve ser entre 1 e 12")
        Integer month,

        @NotNull(message = "O dia inicial é obrigatório")
        @Min(value = 1, message = "O dia inicial deve ser entre 1 e 31")
        @Max(value = 31, message = "O dia inicial deve ser entre 1 e 31")
        Integer startDay,

        @NotNull(message = "O dia final é obrigatório")
        @Min(value = 1, message = "O dia final deve ser entre 1 e 31")
        @Max(value = 31, message = "O dia final deve ser entre 1 e 31")
        Integer endDay,

        // true: o período se repete nos próximos meses
        Boolean fixed
) {
}
