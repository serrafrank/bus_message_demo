package com.bus.demo.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.EntityId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test to verify that EntityIdRegistry automatically discovers and registers
 * EntityId implementations, providing a scalable solution for deserialization.
 */
@SpringBootTest
class EntityIdRegistryTest {

    @Autowired
    private EntityIdRegistry entityIdRegistry;

    @Test
    @DisplayName("Should automatically discover and register EntityId implementations")
    void shouldAutomaticallyDiscoverAndRegisterEntityIdImplementations() {
        // Then - Should have registered at least BankAccountId
        assertThat(entityIdRegistry.getRegisteredTypesCount()).isGreaterThanOrEqualTo(1);
    }

    @Test
    @DisplayName("Should create BankAccountId from string value using registry")
    void shouldCreateBankAccountIdFromStringValueUsingRegistry() {
        // Given
        BankAccountId originalId = BankAccountId.generate();
        String value = originalId.value();

        // When
        EntityId result = entityIdRegistry.createFromValue(value);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(BankAccountId.class);
        assertThat(result.value()).isEqualTo(value);
        assertThat(result.prefix()).isEqualTo(BankAccountId.PREFIX);
    }

    @Test
    @DisplayName("Should handle null and empty values gracefully")
    void shouldHandleNullAndEmptyValuesGracefully() {
        // When & Then - null value
        EntityId resultNull = entityIdRegistry.createFromValue(null);
        assertThat(resultNull).isNull();

        // When & Then - empty value
        EntityId resultEmpty = entityIdRegistry.createFromValue("");
        assertThat(resultEmpty).isNull();

        // When & Then - whitespace value
        EntityId resultWhitespace = entityIdRegistry.createFromValue("   ");
        assertThat(resultWhitespace).isNull();
    }

    @Test
    @DisplayName("Should throw exception for unknown prefix")
    void shouldThrowExceptionForUnknownPrefix() {
        // Given
        String unknownPrefixValue = "UNKNOWN_123e4567-e89b-12d3-a456-426614174000";

        // When & Then
        assertThatThrownBy(() -> entityIdRegistry.createFromValue(unknownPrefixValue))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown EntityId prefix in value: " + unknownPrefixValue);
    }

    @Test
    @DisplayName("Should create correct EntityId type based on prefix without hardcoded checks")
    void shouldCreateCorrectEntityIdTypeBasedOnPrefixWithoutHardcodedChecks() {
        // Given
        String bankAccountValue = BankAccountId.PREFIX + "123e4567-e89b-12d3-a456-426614174000";

        // When
        EntityId result = entityIdRegistry.createFromValue(bankAccountValue);

        // Then
        assertThat(result).isInstanceOf(BankAccountId.class);
        assertThat(result.value()).isEqualTo(bankAccountValue);
        assertThat(result.prefix()).isEqualTo(BankAccountId.PREFIX);
    }
}