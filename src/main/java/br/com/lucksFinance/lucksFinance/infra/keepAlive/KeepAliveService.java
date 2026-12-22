package br.com.lucksFinance.lucksFinance.infra.keepAlive;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * O plano gratis do Render desliga o servidor apos 15 minutos sem receber requisicoes.
 * Esta rotina chama a propria API pelo endereco publico antes disso, para ele nao dormir.
 */
@Service
public class KeepAliveService {

    private static final Logger log = LoggerFactory.getLogger(KeepAliveService.class);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final String url;

    public KeepAliveService(@Value("${app.keep-alive.url}") String url) {
        this.url = url;
    }

    @Scheduled(fixedDelayString = "${app.keep-alive.interval}", initialDelayString = "${app.keep-alive.interval}")
    public void ligar() {
        if (url.isBlank()) return; // fora do Render nao ha o que manter ligado

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/ligar"))
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build();
            int status = httpClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();

            if (status == 200) log.info("Servidor mantido ligado");
            else log.warn("A chamada para manter o servidor ligado respondeu {}", status);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            log.warn("Falha ao manter o servidor ligado: {}", e.toString());
        }
    }
}
