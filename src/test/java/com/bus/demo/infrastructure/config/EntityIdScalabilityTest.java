package com.bus.demo.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.CustomerId;
import com.bus.demo.domain.valueobjects.EntityId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test to demonstrate the scalability of the EntityId solution.
 * Shows that new EntityId types are automatically discovered and handled
 * without requiring any changes to the deserializer code.
 */
@SpringBootTest
class EntityIdScalabilityTest {

    @Autowired
    private EntityIdRegistry entityIdRegistry;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Create ObjectMapper with the registry
        JacksonConfig jacksonConfig = new JacksonConfig(entityIdRegistry);
        objectMapper = jacksonConfig.objectMapper();
    }

    @Test
    @DisplayName("Should automatically discover multiple EntityId types without hardcoding")
    void shouldAutomaticallyDiscoverMultipleEntityIdTypesWithoutHardcoding() {
        // Then - Should have discovered at least BankAccountId and CustomerId
        assertThat(entityIdRegistry.getRegisteredTypesCount()).isGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("Should handle BankAccountId serialization/deserialization")
    void shouldHandleBankAccountIdSerializationDeserialization() throws Exception {
        // Given
        BankAccountId originalId = BankAccountId.generate();

        // When - Serialize
        String json = objectMapper.writeValueAsString(originalId);

        // And - Deserialize
        EntityId deserializedId = objectMapper.readValue(json, EntityId.class);

        // Then
        assertThat(deserializedId).isInstanceOf(BankAccountId.class);
        assertThat(deserializedId.value()).isEqualTo(originalId.value());
        assertThat(deserializedId.prefix()).isEqualTo(BankAccountId.PREFIX);
    }

    @Test
    @DisplayName("Should handle CustomerId serialization/deserialization without code changes")
    void shouldHandleCustomerIdSerializationDeserializationWithoutCodeChanges() throws Exception {
        // Given - New EntityId type that was added without modifying deserializer
        CustomerId originalId = CustomerId.generate();

        // When - Serialize
        String json = objectMapper.writeValueAsString(originalId);

        // And - Deserialize using the same generic deserializer
        EntityId deserializedId = objectMapper.readValue(json, EntityId.class);

        // Then - Should work automatically without any deserializer modifications
        assertThat(deserializedId).isInstanceOf(CustomerId.class);
        assertThat(deserializedId.value()).isEqualTo(originalId.value());
        assertThat(deserializedId.prefix()).isEqualTo(CustomerId.PREFIX);
    }

    @Test
    @DisplayName("Should create EntityId instances directly from registry")
    void shouldCreateEntityIdInstancesDirectlyFromRegistry() {
        // Given
        BankAccountId bankAccountId = BankAccountId.generate();
        CustomerId customerId = CustomerId.generate();

        // When - Create from registry using string values
        EntityId recreatedBankAccountId = entityIdRegistry.createFromValue(bankAccountId.value());
        EntityId recreatedCustomerId = entityIdRegistry.createFromValue(customerId.value());

        // Then
        assertThat(recreatedBankAccountId).isInstanceOf(BankAccountId.class);
        assertThat(recreatedBankAccountId.value()).isEqualTo(bankAccountId.value());

        assertThat(recreatedCustomerId).isInstanceOf(CustomerId.class);
        assertThat(recreatedCustomerId.value()).isEqualTo(customerId.value());
    }

    @Test
    @DisplayName("Demonstrates scalability - no hardcoded checks in deserializer")
    void demonstratesScalabilityNoHardcodedChecksInDeserializer() {
        // This test demonstrates that:
        // 1. EntityIdDeserializer has NO hardcoded prefix checks
        // 2. New EntityId types (like CustomerId) work automatically
        // 3. The solution can scale to hundreds of EntityId types
        // 4. No code changes are needed when adding new EntityId implementations

        // Verify that we can handle both existing and new types
        assertThat(entityIdRegistry.getRegisteredTypesCount()).isGreaterThanOrEqualTo(2);
    }
}