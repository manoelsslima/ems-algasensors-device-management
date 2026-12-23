package br.com.vortrix.device.management.api.client.impl;

import br.com.vortrix.device.management.api.client.SensorMonitoringClient;
import br.com.vortrix.device.management.api.client.SensorMonitoringClientBadGatewayException;
import io.hypersistence.tsid.TSID;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Component
public class SensorMonitoringClientImpl implements SensorMonitoringClient {

    private final RestClient restClient;

    /**
     * O defaultStatusHandler faz com que, quando houver uma exeção na outra API (servidor),
     * ele tratará como {@link SensorMonitoringClientBadGatewayException}.
     *
     * @param builder builder do RestClient
     */
    public SensorMonitoringClientImpl(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://localhost:8082")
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

    @Override
    public void enableMonitoring(TSID sensorId) {
        restClient.put()
                .uri("/api/sensors/{sensorId}/monitoring/enable", sensorId)
                .retrieve() // executa a chamada
                .toBodilessEntity();
    }

    @Override
    public void disableMonitoring(TSID sensorId) {
        restClient.delete()
                .uri("/api/sensors/{sensorId}/monitoring/enable", sensorId)
                .retrieve()
                .toBodilessEntity();
    }
}
