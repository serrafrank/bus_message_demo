package com.bus.demo.infrastructure.fake;

import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import java.math.BigDecimal;
import net.datafaker.Faker;

/**
 * Test builder for BankAccount using "with" pattern and datafaker for realistic test data.
 */
public class BankAccountTestBuilder {

    private static final Faker faker = new Faker();

    private BankAccountId accountId = BankAccountId.generate();

    private String ownerName = faker.name().fullName();

    private Money initialBalance = Money.of(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 10000)), "EUR");

    private BankAccountTestBuilder() {
        // Private constructor to force use of static factory method
    }

    public static BankAccountTestBuilder aBankAccount() {
        return new BankAccountTestBuilder();
    }

    public BankAccountTestBuilder withAccountId(final BankAccountId accountId) {
        this.accountId = accountId;
        return this;
    }

    public BankAccountTestBuilder withOwnerName(final String ownerName) {
        this.ownerName = ownerName;
        return this;
    }

    public BankAccountTestBuilder withInitialBalance(final Money initialBalance) {
        this.initialBalance = initialBalance;
        return this;
    }

    public BankAccountTestBuilder withInitialBalance(final BigDecimal amount, final String currency) {
        this.initialBalance = Money.of(amount, currency);
        return this;
    }

    public BankAccountTestBuilder withRandomData() {
        this.accountId = BankAccountId.generate();
        this.ownerName = faker.name().fullName();
        this.initialBalance = Money.of(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 10000)), "EUR");
        return this;
    }

    public BankAccountTestBuilder withEuroBalance(final BigDecimal amount) {
        this.initialBalance = Money.of(amount, "EUR");
        return this;
    }

    public BankAccountTestBuilder withUsdBalance(final BigDecimal amount) {
        this.initialBalance = Money.of(amount, "USD");
        return this;
    }

    public BankAccountTestBuilder withGbpBalance(final BigDecimal amount) {
        this.initialBalance = Money.of(amount, "GBP");
        return this;
    }

    public BankAccount build() {
        return new BankAccount(accountId, ownerName, initialBalance);
    }

    // Convenience methods for common test scenarios
    public static BankAccount buildWithDefaults() {
        return aBankAccount().build();
    }

    public static BankAccount buildWithEuroBalance(final BigDecimal amount) {
        return aBankAccount().withEuroBalance(amount).build();
    }

    public static BankAccount buildWithRandomOwner() {
        return aBankAccount().withRandomData().build();
    }
}