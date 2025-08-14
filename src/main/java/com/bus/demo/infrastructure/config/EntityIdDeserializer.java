package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.EntityId;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;

/**
 * Jackson deserializer for EntityId implementations.
 * Uses EntityIdRegistry to deserialize string values back to the appropriate
 * EntityId implementation based on prefix pattern automatically.
 * This approach scales to hundreds of EntityId types without hardcoded checks.
 */
public class EntityIdDeserializer extends JsonDeserializer<EntityId> {

    private final EntityIdRegistry entityIdRegistry;

    public EntityIdDeserializer(EntityIdRegistry entityIdRegistry) {
        this.entityIdRegistry = entityIdRegistry;
    }

    @Override
    public EntityId deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        // Use the registry to create the appropriate EntityId instance
        return entityIdRegistry.createFromValue(value);
    }
}