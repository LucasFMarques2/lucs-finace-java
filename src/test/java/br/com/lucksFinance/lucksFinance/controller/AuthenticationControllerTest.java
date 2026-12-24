package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.infra.exception.TooManyAttemptsException;
import br.com.lucksFinance.lucksFinance.infra.security.RateLimiter;
import br.com.lucksFinance.lucksFinance.infra.security.TokenService;
import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.AuthenticationDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.LoginResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.RegisterDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.messageDTO.MessageResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserReposytory userReposytory;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenService tokenService;
    @Mock
    private RateLimiter rateLimiter;

    @InjectMocks
    private AuthenticationController controller;

    @Test
    @DisplayName("cadastro com email repetido é recusado com mensagem")
    void duplicatedEmail() {
        when(userReposytory.existsByUserEmail("lucas@gmail.com")).thenReturn(true);

        assertThatThrownBy(() -> controller.register(new RegisterDTO("Lucas", "lucas@gmail.com", "12345678")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Este email já está cadastrado");

        verify(userReposytory, never()).save(any());
    }

    @Test
    @DisplayName("cadastro salva a senha criptografada e responde 201")
    void registers() {
        when(userReposytory.existsByUserEmail("novo@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("12345678")).thenReturn("$2a$10$hash");

        ResponseEntity<MessageResponseDTO> response = controller.register(new RegisterDTO("Lucas", "novo@gmail.com", "12345678"));

        ArgumentCaptor<UserEntity> saved = ArgumentCaptor.forClass(UserEntity.class);
        verify(userReposytory).save(saved.capture());
        assertThat(saved.getValue().getUserEmail()).isEqualTo("novo@gmail.com");
        assertThat(saved.getValue().getUserPassoword()).isEqualTo("$2a$10$hash");
        assertThat(response.getStatusCode().value()).isEqualTo(201);
    }

    @Test
    @DisplayName("login certo devolve o token")
    void login() {
        UserDetailsImp user = new UserDetailsImp(1, "Lucas", "lucas@gmail.com", "$2a$10$hash");
        when(authenticationManager.authenticate(any()))
                .thenReturn(new UsernamePasswordAuthenticationToken(user, null, List.of()));
        when(tokenService.generaToken(user)).thenReturn("jwt-123");

        ResponseEntity<LoginResponseDTO> response = controller.login(new AuthenticationDTO("lucas@gmail.com", "12345678"));

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().token()).isEqualTo("jwt-123");
    }

    @Test
    @DisplayName("login errado deixa a exceção subir para o GlobalExceptionHandler (401)")
    void wrongPassword() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> controller.login(new AuthenticationDTO("lucas@gmail.com", "errada")))
                .isInstanceOf(BadCredentialsException.class);

        verify(rateLimiter).record(any(), any());
    }

    @Test
    @DisplayName("depois de muitas senhas erradas, nem tenta autenticar")
    void blockedEmail() {
        when(rateLimiter.isBlocked("falhas:lucas@gmail.com", 20)).thenReturn(true);

        assertThatThrownBy(() -> controller.login(new AuthenticationDTO("Lucas@gmail.com", "12345678")))
                .isInstanceOf(TooManyAttemptsException.class);

        verify(authenticationManager, never()).authenticate(any());
    }
}
