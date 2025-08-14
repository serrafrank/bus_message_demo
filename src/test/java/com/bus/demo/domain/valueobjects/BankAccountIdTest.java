package com.bus.demo.domain.valueobjects;

import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class BankAccountIdTest {

    @ParameterizedTest
    @DisplayName("Test AccountId constructor with valid input")
    @MethodSource("validAccountIdProvider")
    public void testAccountIdConstructorWithValidInput(final String input, final String expected) {
        // Given: a valid account ID input

        // When: creating an AccountId with the input
        final BankAccountId bankAccountId = new BankAccountId(input);

        // Then: the value should match the expected value
        Assertions.assertEquals(expected, bankAccountId.value());
    }

    static Stream<Arguments> validAccountIdProvider() {
        final String validId = "ACC_550e8400-e29b-41d4-a716-446655440000";
        return Stream.of(
                Arguments.of(validId, validId),
                Arguments.of("  " + validId + "  ", validId)
        );
    }

    @ParameterizedTest
    @DisplayName("Test AccountId constructor with invalid input")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    public void testAccountIdConstructorWithInvalidInput(final String invalidInput) {
        // Given: an invalid account ID input

        // When/Then: creating an AccountId should throw IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class, () -> new BankAccountId(invalidInput));
    }

    @Test
    @DisplayName("Test AccountId.generate method")
    public void testAccountIdGenerate() {
        // Given: no preconditions

        // When: generating a new AccountId
        final BankAccountId bankAccountId = BankAccountId.generate();

        // Then: the generated ID should have the correct format
        final String value = bankAccountId.value();
        Assertions.assertTrue(value.startsWith(BankAccountId.PREFIX),
                "Generated AccountId should start with " + BankAccountId.PREFIX);

        // And: the part after the prefix should be a valid UUID
        final String uuidPart = value.substring((BankAccountId.PREFIX).length());
        Assertions.assertDoesNotThrow(() -> UUID.fromString(uuidPart),
                "The part after prefix should be a valid UUID");
    }

    @ParameterizedTest
    @DisplayName("Test AccountId.of method with valid input")
    @MethodSource("validAccountIdStringProvider")
    public void testAccountIdOfWithValidInput(final String validIdString) {
        // Given: a valid account ID string

        // When: creating an AccountId using the of method
        final BankAccountId bankAccountId = BankAccountId.of(validIdString);

        // Then: the value should be preserved
        Assertions.assertEquals(validIdString, bankAccountId.value());
    }

    static Stream<String> validAccountIdStringProvider() {
        return Stream.of(
                BankAccountId.PREFIX + "550e8400-e29b-41d4-a716-446655440000",
                BankAccountId.PREFIX + "123e4567-e89b-12d3-a456-426614174000"
        );
    }

    @ParameterizedTest
    @DisplayName("Test AccountId.of method with invalid inputs")
    @NullAndEmptySource
    @ValueSource(strings = {
            "ACC550e8400-e29b-41d4-a716-446655440000",
            "WRONG_123_550e8400-e29b-41d4-a716-446655440000",
            "ACC_123_not-a-valid-uuid",
            "ACC_550e8400-41d4-a716-446655440000",
            "ACC_123_EXTRA_550e8400-e29b-41d4-a716-446655440000"
    })
    public void testAccountIdOfWithInvalidInputs(final String invalidInput) {
        // Given: an invalid account ID string

        // When/Then: creating an AccountId using the of method should throw IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class, () -> BankAccountId.of(invalidInput));
    }

    @ParameterizedTest
    @DisplayName("Test AccountId equality - equal cases")
    @MethodSource("equalAccountIdProvider")
    public void testAccountIdEquality_WhenEqual(final String id1, final String id2, final String description) {
        // Given: two AccountId objects with the same values
        final BankAccountId bankAccountId1 = new BankAccountId(id1);
        final BankAccountId bankAccountId2 = new BankAccountId(id2);

        // When: comparing the AccountId objects
        // Then: they should be equal and have the same hash code
        Assertions.assertEquals(bankAccountId1, bankAccountId2, description);
        Assertions.assertEquals(bankAccountId1.hashCode(), bankAccountId2.hashCode(),
                "Equal objects should have the same hash code");
    }

    @ParameterizedTest
    @DisplayName("Test AccountId equality - not equal cases")
    @MethodSource("notEqualAccountIdProvider")
    public void testAccountIdEquality_WhenNotEqual(final String id1, final String id2, final String description) {
        // Given: two AccountId objects with different values
        final BankAccountId bankAccountId1 = new BankAccountId(id1);
        final BankAccountId bankAccountId2 = new BankAccountId(id2);

        // When: comparing the AccountId objects
        // Then: they should not be equal
        Assertions.assertNotEquals(bankAccountId1, bankAccountId2, description);
    }

    static Stream<Arguments> equalAccountIdProvider() {
        return Stream.of(
                Arguments.of("ACC_550e8400-e29b-41d4-a716-446655440000",
                        "ACC_550e8400-e29b-41d4-a716-446655440000",
                        "AccountIds with same value should be equal"),
                Arguments.of("ACC_123e4567-e89b-12d3-a456-426614174000",
                        "ACC_123e4567-e89b-12d3-a456-426614174000",
                        "Another pair of equal AccountIds should be equal")
        );
    }

    static Stream<Arguments> notEqualAccountIdProvider() {
        return Stream.of(
                Arguments.of("ACC_550e8400-e29b-41d4-a716-446655440000",
                        "ACC_550e8400-e29b-41d4-a716-446655440001",
                        "AccountIds with different values should not be equal")
        );
    }
}
