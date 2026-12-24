package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.infra.exception.TooManyAttemptsException;
import br.com.lucksFinance.lucksFinance.infra.security.PasswordRules;
import br.com.lucksFinance.lucksFinance.infra.security.RateLimiter;
import br.com.lucksFinance.lucksFinance.infra.security.TokenService;
import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.AuthenticationDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.LoginResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.RegisterDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.messageDTO.MessageResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Locale;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private static final int MAX_FAILURES_PER_EMAIL = 20;
    private static final Duration FAILURE_WINDOW = Duration.ofMinutes(15);

    private final AuthenticationManager authenticationManager;
    private final UserReposytory userReposytory;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RateLimiter rateLimiter;

    public AuthenticationController(AuthenticationManager authenticationManager,
                                    UserReposytory userReposytory,
                                    PasswordEncoder passwordEncoder,
                                    TokenService tokenService,
                                    RateLimiter rateLimiter) {
        this.authenticationManager = authenticationManager;
        this.userReposytory = userReposytory;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid AuthenticationDTO data) {
        var credentials = new UsernamePasswordAuthenticationToken(data.email(), data.password());

        // segura também quem troca de IP para testar senhas do mesmo email
        String failuresKey = "falhas:" + data.email().toLowerCase(Locale.ROOT);
        if (rateLimiter.isBlocked(failuresKey, MAX_FAILURES_PER_EMAIL)) {
            throw new TooManyAttemptsException("Muitas tentativas. Aguarde 15 minutos e tente de novo.");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(credentials);
        } catch (BadCredentialsException e) {
            rateLimiter.record(failuresKey, FAILURE_WINDOW);
            throw e;
        }

        String token = tokenService.generaToken((UserDetailsImp) authentication.getPrincipal());
        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/registro")
    public ResponseEntity<MessageResponseDTO> register(@RequestBody @Valid RegisterDTO data) {
        PasswordRules.validateLength(data.password());

        if (userReposytory.existsByUserEmail(data.email())) {
            throw new BusinessException("Este email já está cadastrado");
        }

        UserEntity user = new UserEntity();
        user.setUserName(data.name());
        user.setUserEmail(data.email());
        user.setUserPassword(passwordEncoder.encode(data.password()));
        userReposytory.save(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponseDTO("Usuário cadastrado com sucesso"));
    }
}
