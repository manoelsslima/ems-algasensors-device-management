package br.com.vortrix.device.management.api.client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * AtConfiguration: Vai instanciar o Bean do SensorMonitoringClient
 */
@Configuration
public class RestClientConfig {

    /**
     * Para gerar a instância de {@link SensorMonitoringClient} dinamicamente,
     * é preciso usar o {@link RestClientAdapter}.
     * @param factory factory de {@link RestClient}
     * @return {@link SensorMonitoringClient}
     */
    @Bean
    public SensorMonitoringClient sensorMonitoringClient(RestClientFactory factory) {
        RestClient restClient = factory.temperatureMonitoringRestClient();

        // instancia dinamicamente o RestClient
        RestClientAdapter adapter = RestClientAdapter.create(restClient);

        // cria um proxy para a interface SensorMonitoringClient, com base nas anotações dela @xxxExchange
        // assim, a SensorMonitoringClientImpl não é mais necessária
        HttpServiceProxyFactory proxyFactory = HttpServiceProxyFactory.builderFor(adapter).build();

        return proxyFactory.createClient(SensorMonitoringClient.class);
    }
}
