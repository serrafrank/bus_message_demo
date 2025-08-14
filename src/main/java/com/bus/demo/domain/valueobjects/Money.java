package com.bus.demo.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.money.MonetaryAmount;
import org.springframework.util.Assert;

/**
 * Value object representing money using JSR 354 (Java Money API).
 * Supports EUR, USD, and JPY currencies.
 */
public record Money(MonetaryAmount amount) {

    public Money {
        Assert.notNull(amount, "Amount cannot be null");
    }

    /**
     * Creates a Money instance with the specified amount and currency.
     *
     * @param amount the monetary amount
     * @param currencyCode the currency code (EUR, USD, JPY)
     * @return a new Money instance
     */
    public static Money of(final BigDecimal amount, final String currencyCode) {
        Assert.notNull(amount, "Amount cannot be null");
        Assert.hasText(currencyCode, "Currency cannot be null or empty");
        Assert.isTrue(amount.compareTo(BigDecimal.ZERO) >= 0, "Amount cannot be negative");

        final CurrencyEnum currency = CurrencyEnum.fromCode(currencyCode);
        final MonetaryAmount monetaryAmount = org.javamoney.moneta.Money.of(amount, currency.getCurrencyUnit());
        return new Money(monetaryAmount);
    }

    /**
     * Get the numeric amount as BigDecimal.
     *
     * @return the amount as BigDecimal
     */
    public BigDecimal getNumberStripped() {
        return amount.getNumber().numberValue(BigDecimal.class)
                .setScale(amount.getCurrency().getDefaultFractionDigits(), RoundingMode.HALF_UP);
    }

    /**
     * Get the currency code (e.g., "EUR", "USD", "JPY").
     *
     * @return the currency code
     */
    public String currency() {
        return amount.getCurrency().getCurrencyCode();
    }

    /**
     * Add another Money object to this one.
     *
     * @param other the Money to add
     * @return a new Money with the sum
     */
    public Money add(final Money other) {
        Assert.notNull(other, "Other money cannot be null");
        final MonetaryAmount result = this.amount.add(other.amount);
        return new Money(result);
    }

    /**
     * Subtract another Money object from this one.
     *
     * @param other the Money to subtract
     * @return a new Money with the difference
     * @throws IllegalArgumentException if the result would be negative
     */
    public Money subtract(final Money other) {
        Assert.notNull(other, "Other money cannot be null");
        final MonetaryAmount result = this.amount.subtract(other.amount);

        // Check if result is negative
        if (result.isNegative()) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        return new Money(result);
    }

    /**
     * Check if this Money is greater than or equal to another Money.
     *
     * @param other the Money to compare with
     * @return true if this Money is greater than or equal to the other
     */
    public boolean isGreaterThanOrEqual(final Money other) {
        Assert.notNull(other, "Other money cannot be null");
        return this.amount.isGreaterThanOrEqualTo(other.amount);
    }
}
