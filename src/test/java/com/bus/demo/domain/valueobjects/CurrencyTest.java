package com.bus.demo.domain.valueobjects;

import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

public class CurrencyTest {

    @ParameterizedTest
    @DisplayName("Test CurrencyEnum supports required currencies")
    @MethodSource("supportedCurrenciesProvider")
    public void testCurrencyEnumSupportsRequiredCurrencies(final CurrencyEnum currency) {
        // Given: a supported currency enum value

        // When: checking if the currency is not null
        // Then: the currency should exist
        Assertions.assertNotNull(currency);
    }

    @ParameterizedTest
    @DisplayName("Test CurrencyEnum currency codes are correct")
    @MethodSource("currencyCodeProvider")
    public void testCurrencyEnumCurrencyCodesAreCorrect(final CurrencyEnum currency, final String expectedCode) {
        // Given: a currency enum and its expected code

        // When: getting the currency code
        final String actualCode = currency.getCurrencyUnit().getCurrencyCode();

        // Then: the code should match the expected value
        Assertions.assertEquals(expectedCode, actualCode);
    }

    static Stream<CurrencyEnum> supportedCurrenciesProvider() {
        return Stream.of(CurrencyEnum.EUR, CurrencyEnum.USD, CurrencyEnum.JPY);
    }

    static Stream<Arguments> currencyCodeProvider() {
        return Stream.of(
                Arguments.of(CurrencyEnum.EUR, "EUR"),
                Arguments.of(CurrencyEnum.USD, "USD"),
                Arguments.of(CurrencyEnum.JPY, "JPY")
        );
    }

    @ParameterizedTest
    @DisplayName("Test CurrencyEnum.fromCode with valid codes")
    @MethodSource("validCurrencyCodesProvider")
    public void testCurrencyEnumFromCodeWithValidCodes(final String code, final CurrencyEnum expectedCurrency) {
        // Given: a valid currency code

        // When: creating currency enum from code
        final CurrencyEnum actualCurrency = CurrencyEnum.fromCode(code);

        // Then: the correct currency enum should be returned
        Assertions.assertEquals(expectedCurrency, actualCurrency);
    }

    @ParameterizedTest
    @DisplayName("Test CurrencyEnum.fromCode with invalid codes")
    @NullAndEmptySource
    @ValueSource(strings = {"GBP"})
    public void testCurrencyEnumFromCodeWithInvalidCodes(final String invalidCode) {
        // Given: an invalid currency code

        // When/Then: creating currency enum from invalid code should throw IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class, () -> CurrencyEnum.fromCode(invalidCode));
    }

    static Stream<Arguments> validCurrencyCodesProvider() {
        return Stream.of(
                Arguments.of("EUR", CurrencyEnum.EUR),
                Arguments.of("USD", CurrencyEnum.USD),
                Arguments.of("JPY", CurrencyEnum.JPY),
                Arguments.of("eur", CurrencyEnum.EUR),
                Arguments.of("usd", CurrencyEnum.USD),
                Arguments.of("jpy", CurrencyEnum.JPY)
        );
    }

    @ParameterizedTest
    @DisplayName("Test CurrencyEnum.isSupported with supported currencies")
    @ValueSource(strings = {"EUR", "USD", "JPY", "eur", "usd", "jpy"})
    public void testCurrencyEnumIsSupportedWithSupportedCurrencies(final String supportedCode) {
        // Given: a supported currency code

        // When: checking if the currency is supported
        final boolean isSupported = CurrencyEnum.isSupported(supportedCode);

        // Then: the result should be true
        Assertions.assertTrue(isSupported);
    }

    @ParameterizedTest
    @DisplayName("Test CurrencyEnum.isSupported with unsupported currencies")
    @NullAndEmptySource
    @ValueSource(strings = {"GBP", "CHF", "CAD"})
    public void testCurrencyEnumIsSupportedWithUnsupportedCurrencies(final String unsupportedCode) {
        // Given: an unsupported currency code

        // When: checking if the currency is supported
        final boolean isSupported = CurrencyEnum.isSupported(unsupportedCode);

        // Then: the result should be false
        Assertions.assertFalse(isSupported);
    }

    @ParameterizedTest
    @DisplayName("Test Money creation with JSR 354")
    @MethodSource("moneyCreationProvider")
    public void testMoneyCreation(final BigDecimal amount, final String currency) {
        // Given: an amount and currency

        // When: creating a Money object
        final Money money = Money.of(amount, currency);

        // Then: the amount and currency should be preserved
        Assertions.assertEquals(0, amount.compareTo(money.getNumberStripped()),
                "Amount should be preserved");
        Assertions.assertEquals(currency, money.currency(),
                "Currency should be preserved");
    }

    static Stream<Arguments> moneyCreationProvider() {
        return Stream.of(
                Arguments.of(new BigDecimal("100.50"), "EUR"),
                Arguments.of(new BigDecimal("200.75"), "USD"),
                Arguments.of(new BigDecimal("10000"), "JPY")
        );
    }

    @ParameterizedTest
    @DisplayName("Test Money arithmetic operations")
    @MethodSource("moneyArithmeticProvider")
    public void testMoneyArithmeticOperations(final BigDecimal amount1, final BigDecimal amount2,
            final String currency, final String operation,
            final BigDecimal expectedResult) {
        // Given: two Money objects with the same currency
        final Money money1 = Money.of(amount1, currency);
        final Money money2 = Money.of(amount2, currency);

        // When: performing the arithmetic operation
        final Money result;
        if ("add".equals(operation)) {
            result = money1.add(money2);
        } else if ("subtract".equals(operation)) {
            result = money1.subtract(money2);
        } else {
            throw new IllegalArgumentException("Unsupported operation: " + operation);
        }

        // Then: the result should be correct
        Assertions.assertEquals(0, expectedResult.compareTo(result.getNumberStripped()),
                "Result should be " + expectedResult + " " + currency);
        Assertions.assertEquals(currency, result.currency());
    }

    static Stream<Arguments> moneyArithmeticProvider() {
        return Stream.of(
                Arguments.of(new BigDecimal("100"), new BigDecimal("50"), "EUR", "add", new BigDecimal("150")),
                Arguments.of(new BigDecimal("200"), new BigDecimal("75"), "USD", "add", new BigDecimal("275")),
                Arguments.of(new BigDecimal("100"), new BigDecimal("50"), "EUR", "subtract", new BigDecimal("50")),
                Arguments.of(new BigDecimal("200"), new BigDecimal("75"), "USD", "subtract", new BigDecimal("125"))
        );
    }

    @ParameterizedTest
    @DisplayName("Test Money comparison operations")
    @MethodSource("moneyComparisonProvider")
    public void testMoneyComparison(final BigDecimal amount1, final BigDecimal amount2,
            final String currency, final boolean expectedResult,
            final String description) {
        // Given: two Money objects with specified amounts
        final Money money1 = Money.of(amount1, currency);
        final Money money2 = Money.of(amount2, currency);

        // When: comparing the Money objects using isGreaterThanOrEqual
        final boolean isGreaterThanOrEqual = money1.isGreaterThanOrEqual(money2);

        // Then: the comparison result should match the expected value
        Assertions.assertEquals(expectedResult, isGreaterThanOrEqual, description);
    }

    static Stream<Arguments> moneyComparisonProvider() {
        return Stream.of(
                Arguments.of(new BigDecimal("100"), new BigDecimal("50"), "EUR", true,
                        "100 EUR should be greater than or equal to 50 EUR"),
                Arguments.of(new BigDecimal("100"), new BigDecimal("100"), "EUR", true,
                        "100 EUR should be equal to 100 EUR"),
                Arguments.of(new BigDecimal("50"), new BigDecimal("100"), "EUR", false,
                        "50 EUR should be less than 100 EUR"),
                Arguments.of(new BigDecimal("200"), new BigDecimal("150"), "USD", true,
                        "200 USD should be greater than or equal to 150 USD")
        );
    }

    @ParameterizedTest
    @DisplayName("Test Money validation with invalid amounts")
    @MethodSource("invalidAmountProvider")
    public void testMoneyValidationWithInvalidAmounts(final BigDecimal invalidAmount, final String description) {
        // Given: an invalid amount and valid currency
        final String validCurrency = "EUR";

        // When/Then: creating Money with invalid amount should throw IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Money.of(invalidAmount, validCurrency), description);
    }

    static Stream<Arguments> invalidAmountProvider() {
        return Stream.of(
                Arguments.of(new BigDecimal("-10"), "Negative amount should be rejected"),
                Arguments.of(new BigDecimal("-100.50"), "Negative decimal amount should be rejected"),
                Arguments.of(null, "Null amount should be rejected")
        );
    }

    @ParameterizedTest
    @DisplayName("Test Money validation with invalid currency")
    @NullAndEmptySource
    @ValueSource(strings = {"GBP", "CHF", "CAD"})
    public void testMoneyValidationWithInvalidCurrency(final String invalidCurrency) {
        // Given: a valid amount and invalid currency
        final BigDecimal validAmount = new BigDecimal("100");

        // When/Then: creating Money with invalid currency should throw IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Money.of(validAmount, invalidCurrency));
    }
}
