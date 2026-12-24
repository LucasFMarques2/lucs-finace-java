package br.com.lucksFinance.lucksFinance.infra.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimiterTest {

    private static final Duration MINUTE = Duration.ofMinutes(1);

    private final AtomicLong now = new AtomicLong();
    private final RateLimiter limiter = new RateLimiter(now::get);

    @Test
    @DisplayName("barra só o que passa do limite e libera na próxima janela")
    void limitsPerWindow() {
        assertThat(limiter.exceeds("ip", 2, MINUTE)).isFalse();
        assertThat(limiter.exceeds("ip", 2, MINUTE)).isFalse();
        assertThat(limiter.exceeds("ip", 2, MINUTE)).isTrue();

        now.addAndGet(MINUTE.toMillis());
        assertThat(limiter.exceeds("ip", 2, MINUTE)).isFalse();
    }

    @Test
    @DisplayName("cada chave tem a própria contagem")
    void independentKeys() {
        limiter.record("a", MINUTE);

        assertThat(limiter.isBlocked("a", 1)).isTrue();
        assertThat(limiter.isBlocked("b", 1)).isFalse();
    }
}
