package br.com.lucksFinance.lucksFinance.infra.security;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * Conta tentativas por chave (IP, email...) em janelas de tempo.
 * Fica na memória para não gastar o banco: zera quando o servidor reinicia.
 */
@Component
public class RateLimiter {

    private static final int MAX_KEYS = 20_000;

    private record Window(int count, long expiresAt) {
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final LongSupplier clock;

    public RateLimiter() {
        this(System::currentTimeMillis);
    }

    RateLimiter(LongSupplier clock) {
        this.clock = clock;
    }

    /** Registra uma tentativa e diz se ela passou do limite. */
    public boolean exceeds(String key, int limit, Duration window) {
        return record(key, window) > limit;
    }

    /** Registra uma tentativa e devolve o total na janela atual. */
    public int record(String key, Duration window) {
        long now = clock.getAsLong();
        if (windows.size() >= MAX_KEYS) makeRoom(now);

        return windows.compute(key, (k, current) -> current == null || current.expiresAt() <= now
                ? new Window(1, now + window.toMillis())
                : new Window(current.count() + 1, current.expiresAt())).count();
    }

    /** Consulta sem registrar tentativa. */
    public boolean isBlocked(String key, int limit) {
        Window current = windows.get(key);
        return current != null && current.expiresAt() > clock.getAsLong() && current.count() >= limit;
    }

    private void makeRoom(long now) {
        windows.values().removeIf(window -> window.expiresAt() <= now);
        if (windows.size() >= MAX_KEYS) windows.keySet().stream().limit(MAX_KEYS / 10).forEach(windows::remove);
    }
}
