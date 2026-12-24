package br.com.vortrix.device.management.api.client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * Preferir criar com o builder da classe RestClient, criando uma instância
 * customizada com as configurações que o Spring adiciona.
 */
@Component
@RequiredArgsConstructor
public class RestClientFactory {

    private final RestClient.Builder builder;

    public RestClient temperatureMonitoringRestClient() {
        return builder.baseUrl("http://localhost:8082")
                .requestFactory(generateClientHttpRequestFactory()) // trocar o cliente http, sem ser o SimpleClientHttpRequestFactory
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    throw new SensorMonitoringClientBadGatewayException();
                }) // defaultStatusHandler: adiciona tratamento para exceções
                .build();
    }

    /**
     * Altera as configurações do cliente http padrão.
     *
     * @return um cliente http customizado
     */
    private ClientHttpRequestFactory generateClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(Duration.ofSeconds(5)); // tempo de espera de resposta
        factory.setConnectTimeout(Duration.ofSeconds(3)); // tempo de espera de uma conexão
        return factory;
    }
}
