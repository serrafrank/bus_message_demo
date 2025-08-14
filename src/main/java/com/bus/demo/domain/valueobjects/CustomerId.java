package com.bus.demo.domain.valueobjects;

/**
 * Example EntityId implementation for Customer domain.
 * Demonstrates how new EntityId types can be added without requiring
 * any changes to the EntityIdDeserializer code.
 */
public class CustomerId extends AbstractId {

    private static final String SEPARATOR = "_";

    public static final String PREFIX = "CUST" + SEPARATOR;

    public CustomerId(final String value) {
        super(value);
    }

    public static CustomerId generate() {
        return new CustomerId(generateWithPrefix(PREFIX));
    }

    @Override
    public String prefix() {
        return PREFIX;
    }

    public static CustomerId of(final String value) {
        return new CustomerId(value);
    }
}