package br.com.lucksFinance.lucksFinance.infra.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sobe só o MVC (sem banco, sem segurança) com um controller de mentira
 * que lança cada tipo de erro, e confere a resposta do GlobalExceptionHandler.
 */
class GlobalExceptionHandlerTest {

    public record SampleDTO(
            @NotBlank(message = "Nome é obrigatório") String name,
            @Positive(message = "O valor deve ser maior que zero") BigDecimal value,
            LocalDate dueDate) {
    }

    @RestController
    @RequestMapping("/test")
    public static class SampleController {

        @GetMapping("/business")
        public void business() {
            throw new BusinessException("Você já tem uma fatura com esse nome");
        }

        @GetMapping("/not-found")
        public void notFound() {
            throw new EntityNotFoundException("Fatura não encontrada");
        }

        @GetMapping("/integrity")
        public void integrity() {
            throw new DataIntegrityViolationException("Duplicate entry 'x' for key 'uk'");
        }

        @GetMapping("/credentials")
        public void credentials() {
            throw new BadCredentialsException("Bad credentials");
        }

        @GetMapping("/boom")
        public void boom() {
            throw new IllegalStateException("detalhe interno que não pode vazar");
        }

        @GetMapping("/item/{id}")
        public String item(@PathVariable Integer id) {
            return "ok";
        }

        @PostMapping("/body")
        public String body(@RequestBody @Valid SampleDTO dto) {
            return "ok";
        }
    }

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new SampleController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("regra de negócio vira 409 com a mensagem da exceção")
    void businessException() throws Exception {
        mvc.perform(get("/test/business"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Você já tem uma fatura com esse nome"));
    }

    @Test
    @DisplayName("recurso não encontrado vira 404")
    void notFound() throws Exception {
        mvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Fatura não encontrada"));
    }

    @Test
    @DisplayName("violação de constraint do banco vira 409 sem mostrar o SQL")
    void integrity() throws Exception {
        mvc.perform(get("/test/integrity"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Já existe um registro com esses dados."));
    }

    @Test
    @DisplayName("login com credenciais erradas vira 401")
    void badCredentials() throws Exception {
        mvc.perform(get("/test/credentials"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou senha inválidos"));
    }

    @Test
    @DisplayName("erro inesperado vira 500 genérico, sem vazar detalhes")
    void unexpected() throws Exception {
        mvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Erro interno. Tente novamente em instantes."))
                .andExpect(jsonPath("$.detail").value(not(containsString("detalhe interno"))));
    }

    @Test
    @DisplayName("id com letras vira 400 dizendo qual parâmetro")
    void typeMismatch() throws Exception {
        mvc.perform(get("/test/item/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("\"id\"")));
    }

    @Test
    @DisplayName("@Valid falhando vira 400 com o erro de cada campo")
    void validation() throws Exception {
        mvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"value\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.name").value("Nome é obrigatório"))
                .andExpect(jsonPath("$.errors.value").value("O valor deve ser maior que zero"));
    }

    @Test
    @DisplayName("JSON quebrado vira 400 com mensagem clara")
    void malformedJson() throws Exception {
        mvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("isso não é json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("JSON")));
    }

    @Test
    @DisplayName("data em formato errado vira 400 dizendo o campo e o formato")
    void invalidDate() throws Exception {
        mvc.perform(post("/test/body")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Internet\",\"value\":10,\"dueDate\":\"31-31-2026\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("dueDate")))
                .andExpect(jsonPath("$.detail").value(containsString("dd/MM/aaaa")));
    }

    @Test
    @DisplayName("método errado vira 405")
    void methodNotAllowed() throws Exception {
        mvc.perform(delete("/test/business"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.detail").value(containsString("DELETE")));
    }

    @Test
    @DisplayName("corpo que não é JSON vira 415")
    void unsupportedMediaType() throws Exception {
        mvc.perform(post("/test/body")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("oi"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.detail").value(containsString("JSON")));
    }
}
