package br.com.vortrix.device.management.api.config.jackson;

import io.hypersistence.tsid.TSID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.module.SimpleModule;

/**
 * Adiciona os módulos do Jackson que sabem serializar e desserializar um TSID.
 */
@Configuration
public class TSIDJacksonConfig {

    @Bean
    public JacksonModule tsidModule() {
        SimpleModule module = new SimpleModule();
        module.addSerializer(TSID.class, new TSIDToStringSerializer());
        module.addDeserializer(TSID.class, new StringToTSIDDeserializer());
        return module;
    }
}
