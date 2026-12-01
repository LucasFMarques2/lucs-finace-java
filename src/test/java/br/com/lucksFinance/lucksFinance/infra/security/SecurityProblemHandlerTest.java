package br.com.lucksFinance.lucksFinance.infra.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityProblemHandlerTest {

    private final SecurityProblemHandler handler = new SecurityProblemHandler();

    @Test
    @DisplayName("sem token: 401 pedindo para fazer login")
    void noToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/fatura");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.commence(request, response, new InsufficientAuthenticationException("sem token"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith("application/problem+json");
        assertThat(response.getContentAsString())
                .contains("\"status\":401")
                .contains("Faça login para acessar")
                .contains("\"instance\":\"/fatura\"");
    }

    @Test
    @DisplayName("token vencido ou inválido: 401 avisando que a sessão expirou")
    void invalidToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/fatura");
        request.addHeader("Authorization", "Bearer token-vencido");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.commence(request, response, new InsufficientAuthenticationException("token inválido"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("Sua sessão expirou");
    }

    @Test
    @DisplayName("acesso negado: 403 com mensagem")
    void accessDenied() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/fatura");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, new AccessDeniedException("negado"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("não tem permissão");
    }
}
