package com.bus.demo.domain.valueobjects;

public class BankAccountId extends AbstractId {

    private static final String SEPARATOR = "_";

    public static final String PREFIX = "ACC" + SEPARATOR;

    public BankAccountId(final String value) {
        super(value);
    }

    public static BankAccountId generate() {
        return new BankAccountId(generateWithPrefix(PREFIX));
    }

    @Override
    public String prefix() {
        return PREFIX;
    }

    public static BankAccountId of(final String value) {
        // The validation is now handled by AbstractId's validate method
        // which enforces the strict PREFIX + UUID pattern
        return new BankAccountId(value);
    }
}
