package br.com.lucksFinance.lucksFinance.model.dtos.userDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserPatchDTO(
        @Pattern(regexp = ".*\\S.*", message = "Nome não pode ser vazio")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String userName,

        @Pattern(regexp = ".*\\S.*", message = "Email não pode ser vazio")
        @Email(message = "Email inválido")
        @Size(max = 254, message = "Email inválido")
        String userEmail
) {
}
