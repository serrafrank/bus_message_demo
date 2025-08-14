package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.EntityId;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Jackson configuration for custom serialization/deserialization.
 * Registers custom serializers for domain value objects.
 */
@Configuration
@RequiredArgsConstructor
public class JacksonConfig {

    private final EntityIdRegistry entityIdRegistry;

    /**
     * Configures ObjectMapper with custom serializers for EntityId implementations.
     * This resolves the "No serializer found for class EntityId" issue.
     * Uses EntityIdRegistry for generic deserialization that scales to hundreds of EntityId types.
     *
     * @return Configured ObjectMapper with EntityId serialization support
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Create a module for custom serializers
        SimpleModule module = new SimpleModule();
        module.addSerializer(EntityId.class, new EntityIdSerializer());
        module.addDeserializer(EntityId.class, new EntityIdDeserializer(entityIdRegistry));

        // Register the module
        mapper.registerModule(module);
        mapper.registerModule(new JavaTimeModule());

        return mapper;
    }
}