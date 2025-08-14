package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.EntityId;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;

/**
 * Jackson serializer for EntityId implementations.
 * Serializes EntityId objects as simple strings using their value() method.
 */
public class EntityIdSerializer extends JsonSerializer<EntityId> {

    @Override
    public void serialize(EntityId entityId, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (entityId == null) {
            gen.writeNull();
        } else {
            gen.writeString(entityId.value());
        }
    }
}