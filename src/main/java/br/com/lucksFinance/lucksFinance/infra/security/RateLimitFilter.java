package br.com.lucksFinance.lucksFinance.infra.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.HexFormat;

/** Barra excesso de requisições antes de chegar ao banco, que tem uma cota mensal grátis. */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final long MAX_BODY_BYTES = 32 * 1024;

    private final RateLimiter rateLimiter;
    private final SecurityProblemHandler problemHandler;

    @Value("${app.security.requests-per-minute}")
    private int requestsPerMinute;
    @Value("${app.security.requests-per-day}")
    private int requestsPerDay;
    @Value("${app.security.password-attempts}")
    private int passwordAttempts;
    @Value("${app.security.registrations-per-hour}")
    private int registrationsPerHour;
    @Value("${app.security.registrations-per-day}")
    private int registrationsPerDay;
    @Value("${app.security.registration-enabled}")
    private boolean registrationEnabled;

    public RateLimitFilter(RateLimiter rateLimiter, SecurityProblemHandler problemHandler) {
        this.rateLimiter = rateLimiter;
        this.problemHandler = problemHandler;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String ip = clientIp(request);
        String route = request.getMethod() + " " + request.getServletPath();

        if (rateLimiter.exceeds("minuto:" + ip, requestsPerMinute, Duration.ofMinutes(1))) {
            tooMany(request, response, "Muitas requisições seguidas. Aguarde um minuto.", Duration.ofMinutes(1));
            return;
        }
        if (rateLimiter.exceeds("dia:" + ip, requestsPerDay, Duration.ofDays(1))) {
            tooMany(request, response, "Limite diário de uso atingido. Tente novamente amanhã.", Duration.ofHours(1));
            return;
        }
        if (request.getContentLengthLong() > MAX_BODY_BYTES) {
            problemHandler.write(request, response, HttpStatus.CONTENT_TOO_LARGE, "Os dados enviados são grandes demais.");
            return;
        }

        // a troca de senha entra aqui porque também permite testar senhas
        boolean checksPassword = route.equals("POST /auth/login") || route.equals("PATCH /usuario/senha");
        if (checksPassword && rateLimiter.exceeds("senha:" + ip, passwordAttempts, Duration.ofMinutes(15))) {
            tooMany(request, response, "Muitas tentativas. Aguarde 15 minutos e tente de novo.", Duration.ofMinutes(15));
            return;
        }

        if (route.equals("POST /auth/registro")) {
            if (!registrationEnabled) {
                problemHandler.write(request, response, HttpStatus.FORBIDDEN, "Novos cadastros estão fechados no momento.");
                return;
            }
            if (rateLimiter.exceeds("cadastro:" + ip, registrationsPerHour, Duration.ofHours(1))
                    || rateLimiter.exceeds("cadastro:total", registrationsPerDay, Duration.ofDays(1))) {
                tooMany(request, response, "Muitos cadastros seguidos. Tente novamente mais tarde.", Duration.ofHours(1));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void tooMany(HttpServletRequest request, HttpServletResponse response,
                         String detail, Duration retryAfter) throws IOException {
        response.setHeader("Retry-After", String.valueOf(retryAfter.toSeconds()));
        problemHandler.write(request, response, HttpStatus.TOO_MANY_REQUESTS, detail);
    }

    /**
     * No Render, o Cloudflare informa o IP real em CF-Connecting-IP.
     * O X-Forwarded-For não serve: quem faz a requisição consegue falsificar.
     */
    private static String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("CF-Connecting-IP");
        if (ip == null || ip.isBlank() || ip.length() > 45) ip = request.getRemoteAddr();
        return ip.contains(":") ? ipv6Network(ip) : ip;
    }

    /** Em IPv6 uma única conexão tem milhões de endereços: agrupa pela rede (/64). */
    private static String ipv6Network(String ip) {
        try {
            return HexFormat.of().formatHex(InetAddress.getByName(ip).getAddress(), 0, 8);
        } catch (UnknownHostException | IndexOutOfBoundsException e) {
            return ip;
        }
    }
}
