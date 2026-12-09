package br.com.vortrix.device.management.api.config.jackson;

import io.hypersistence.tsid.TSID;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class TSIDToStringSerializer extends ValueSerializer<TSID> {
    @Override
    public void serialize(TSID value, JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
        gen.writeString(value.toString()); // converte o TSID em base32
    }
}
