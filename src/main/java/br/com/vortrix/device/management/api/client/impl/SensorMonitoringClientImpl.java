package br.com.vortrix.device.management.api.client.impl;

import br.com.vortrix.device.management.api.client.RestClientFactory;
import br.com.vortrix.device.management.api.client.SensorMonitoringClient;
import br.com.vortrix.device.management.api.client.SensorMonitoringClientBadGatewayException;
import io.hypersistence.tsid.TSID;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SensorMonitoringClientImpl implements SensorMonitoringClient {

    private final RestClient restClient;

    /**
     * O defaultStatusHandler faz com que, quando houver uma exeção na outra API (servidor),
     * ele tratará como {@link SensorMonitoringClientBadGatewayException}.
     *
     * @param factory factory do RestClient
     */
    public SensorMonitoringClientImpl(RestClientFactory factory) {
        this.restClient = factory.temperatureMonitoringRestClient();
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
