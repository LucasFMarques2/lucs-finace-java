package br.com.lucksFinance.lucksFinance.infra.keepAlive;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class KeepAliveServiceTest {

    private final List<String> calls = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private String url;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            calls.add(exchange.getRequestMethod() + " " + exchange.getRequestURI());
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        server.start();
        url = "http://" + server.getAddress().getAddress().getHostAddress() + ":" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    @DisplayName("ligar chama a rota /ligar do endereço público")
    void callsPublicUrl() {
        new KeepAliveService(url).ligar();

        assertThat(calls).containsExactly("GET /ligar");
    }

    @Test
    @DisplayName("sem endereço público (rodando local) não faz nada")
    void doesNothingLocally() {
        assertThatCode(() -> new KeepAliveService("").ligar()).doesNotThrowAnyException();

        assertThat(calls).isEmpty();
    }

    @Test
    @DisplayName("falha de rede não derruba a rotina")
    void survivesNetworkFailure() {
        server.stop(0);

        assertThatCode(() -> new KeepAliveService(url).ligar()).doesNotThrowAnyException();
    }
}
