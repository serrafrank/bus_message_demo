package com.bus.demo.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.EntityId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test to verify that EntityId serialization/deserialization works correctly
 * with the custom Jackson configuration using the generic EntityIdRegistry approach.
 */
@SpringBootTest
class EntityIdSerializationTest {

    @Autowired
    private EntityIdRegistry entityIdRegistry;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Create ObjectMapper with our custom configuration using the registry
        JacksonConfig jacksonConfig = new JacksonConfig(entityIdRegistry);
        objectMapper = jacksonConfig.objectMapper();
    }

    @Test
    @DisplayName("Should serialize EntityId to JSON string")
    void shouldSerializeEntityIdToJsonString() throws Exception {
        // Given
        BankAccountId accountId = BankAccountId.generate();

        // When
        String json = objectMapper.writeValueAsString(accountId);

        // Then
        assertThat(json).isNotNull();
        assertThat(json).contains(accountId.value());
    }

    @Test
    @DisplayName("Should deserialize JSON string back to EntityId")
    void shouldDeserializeJsonStringBackToEntityId() throws Exception {
        // Given
        BankAccountId originalAccountId = BankAccountId.generate();
        String json = "\"" + originalAccountId.value() + "\"";

        // When
        EntityId deserializedEntityId = objectMapper.readValue(json, EntityId.class);

        // Then
        assertThat(deserializedEntityId).isNotNull();
        assertThat(deserializedEntityId.value()).isEqualTo(originalAccountId.value());
        assertThat(deserializedEntityId).isInstanceOf(BankAccountId.class);
    }

    @Test
    @DisplayName("Should handle round-trip serialization/deserialization")
    void shouldHandleRoundTripSerializationDeserialization() throws Exception {
        // Given
        BankAccountId originalAccountId = BankAccountId.generate();

        // When - Serialize
        String json = objectMapper.writeValueAsString(originalAccountId);

        // And - Deserialize
        EntityId deserializedEntityId = objectMapper.readValue(json, EntityId.class);

        // Then
        assertThat(deserializedEntityId.value()).isEqualTo(originalAccountId.value());
        assertThat(deserializedEntityId.prefix()).isEqualTo(originalAccountId.prefix());
        assertThat(deserializedEntityId).isEqualTo(originalAccountId);
    }
}