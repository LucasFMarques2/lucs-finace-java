package br.com.lucksFinance.lucksFinance.model.dtos.authDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthenticationDTO(
        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email inválido")
        @Size(max = 254, message = "Email inválido")
        String email,

        @NotBlank(message = "Senha é obrigatória")
        @Size(max = 200, message = "Senha inválida")
        String password) {
}
