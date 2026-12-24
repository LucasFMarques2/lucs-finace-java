package br.com.lucksFinance.lucksFinance.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    @Value("${api.security.token.secret}")
    private String secret;

    // o codigo e publico: com um segredo padrao, qualquer pessoa poderia criar um token valido
    @PostConstruct
    void checkSecret() {
        if (secret == null || secret.isBlank() || secret.equals("my-secret-key")) {
            throw new IllegalStateException("Defina a variavel JWT_SECRET com um texto longo e aleatorio");
        }
        if (secret.length() < 32) {
            log.warn("JWT_SECRET tem menos de 32 caracteres. Troque por um texto maior e aleatorio");
        }
    }

    private Instant genExpirantionDate(){
        return LocalDateTime
                .now()
                .plusHours(2)
                .toInstant(ZoneOffset.of("-03:00"));
    }

    public String generaToken(UserDetailsImp user){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.create()
                    .withIssuer("lucks-finance")
                    .withSubject(user.getEmail())
                    .withExpiresAt(genExpirantionDate())
                    .sign(algorithm);

        }catch (JWTCreationException e){
            throw new RuntimeException("Erro ao gerar token: ", e);
        }
    }

    public String validateToken(String token){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("lucks-finance")
                    .build()
                    .verify(token)
                    .getSubject();

        } catch (JWTVerificationException exception) {
            return null;
        }
    }

}
