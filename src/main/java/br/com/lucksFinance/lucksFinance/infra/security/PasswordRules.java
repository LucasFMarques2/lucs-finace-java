package br.com.lucksFinance.lucksFinance.infra.security;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;

import java.nio.charset.StandardCharsets;

public final class PasswordRules {

    /** O BCrypt só aceita 72 bytes. Letras com acento ocupam mais de um. */
    private static final int MAX_BYTES = 72;

    private PasswordRules() {
    }

    public static void validateLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new BusinessException("A senha é longa demais. Use até 72 caracteres, ou menos se tiver acentos");
        }
    }
}
