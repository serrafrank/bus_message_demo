package com.bus.demo.domain.valueobjects;

import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.money.CurrencyUnit;
import javax.money.Monetary;

/**
 * Enum representing the supported currencies in the application.
 * Currently supports EUR, USD, and JPY.
 */
public enum CurrencyEnum {
    EUR(Monetary.getCurrency("EUR")),
    USD(Monetary.getCurrency("USD")),
    JPY(Monetary.getCurrency("JPY"));

    private final CurrencyUnit currencyUnit;

    CurrencyEnum(CurrencyUnit currencyUnit) {
        this.currencyUnit = currencyUnit;
    }

    /**
     * Get the CurrencyUnit associated with this enum value.
     *
     * @return the CurrencyUnit
     */
    public CurrencyUnit getCurrencyUnit() {
        return currencyUnit;
    }

    /**
     * Get a CurrencyEnum by its code (e.g., "EUR", "USD", "JPY").
     *
     * @param code the currency code
     * @return the corresponding CurrencyEnum
     * @throws IllegalArgumentException if the currency code is not supported
     */
    public static CurrencyEnum fromCode(String code) {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("Currency code cannot be null or empty");
        }

        try {
            return CurrencyEnum.valueOf(code.toUpperCase());
        } catch (IllegalArgumentException e) {
            final String supportedCurrencies = Stream.of(CurrencyEnum.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Unsupported currency: " + code + ". Supported currencies are: " + supportedCurrencies);
        }
    }

    /**
     * Check if a currency code is supported.
     *
     * @param code the currency code to check
     * @return true if the currency is supported, false otherwise
     */
    public static boolean isSupported(String code) {
        if (code == null || code.isEmpty()) {
            return false;
        }

        try {
            CurrencyEnum.valueOf(code.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}