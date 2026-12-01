package br.com.lucksFinance.lucksFinance.infra.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class TokenServiceTest {

    private TokenService tokenService;
    private final UserDetailsImp user = new UserDetailsImp(1, "Lucas", "lucas@gmail.com", "hash");

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        // o @Value não roda fora do Spring, então o secret é colocado na mão
        ReflectionTestUtils.setField(tokenService, "secret", "segredo-de-teste");
    }

    @Test
    @DisplayName("o token gerado é válido e guarda o email do usuário")
    void generatedTokenIsValid() {
        String token = tokenService.generaToken(user);

        assertThat(token).isNotBlank();
        assertThat(tokenService.validateToken(token)).isEqualTo("lucas@gmail.com");
    }

    @Test
    @DisplayName("token assinado com outro secret é recusado")
    void otherSecretIsRejected() {
        TokenService other = new TokenService();
        ReflectionTestUtils.setField(other, "secret", "outro-segredo");
        String token = other.generaToken(user);

        assertThat(tokenService.validateToken(token)).isNull();
    }

    @Test
    @DisplayName("token adulterado é recusado")
    void tamperedTokenIsRejected() {
        String token = tokenService.generaToken(user);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThat(tokenService.validateToken(tampered)).isNull();
    }

    @Test
    @DisplayName("texto que não é JWT (ou com espaço na frente) é recusado")
    void garbageIsRejected() {
        String token = tokenService.generaToken(user);

        assertThat(tokenService.validateToken("nao-e-um-jwt")).isNull();
        assertThat(tokenService.validateToken(" " + token)).isNull();
    }
}
