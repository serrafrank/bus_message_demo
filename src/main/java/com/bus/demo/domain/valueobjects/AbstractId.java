package com.bus.demo.domain.valueobjects;

import java.util.UUID;

/**
 * Abstract base class for all ID value objects in the system.
 * This class provides common functionality for ID types including
 * PREFIX + UUID generation pattern.
 */
public abstract class AbstractId implements EntityId {

    private final String value;

    /**
     * Constructor for AbstractId.
     *
     * @param value The string value of the ID
     */
    protected AbstractId(final String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ID value cannot be null or empty");
        }
        this.value = value.trim();
        validate(this.value);
    }

    /**
     * Generate a new ID with the pattern PREFIX + UUID.
     * Subclasses should provide their specific prefix.
     *
     * @param prefix The prefix to use for the ID generation
     * @return A new ID string with the format PREFIX + UUID
     */
    protected static String generateWithPrefix(final String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("Prefix cannot be null or empty");
        }
        return prefix + UUID.randomUUID();
    }

    /**
     * Get the prefix for this ID type.
     * Subclasses must implement this to provide their specific prefix.
     *
     * @return The prefix string for this ID type
     */
    public abstract String prefix();

    /**
     * Get the string value of the ID.
     *
     * @return The ID value
     */
    public String value() {
        return value;
    }

    /**
     * Validate that the given string follows the PREFIX + UUID pattern.
     * This method provides a default implementation that enforces the
     * standard PREFIX + UUID format. Subclasses can override if needed.
     *
     * @param value The string value to validate
     * @throws IllegalArgumentException if the value is invalid
     */
    protected void validate(final String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ID value cannot be null or empty");
        }

        final String prefix = prefix();
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("Prefix cannot be null or empty");
        }

        // Ensure the value starts with the prefix
        if (!value.startsWith(prefix)) {
            throw new IllegalArgumentException("ID must start with '" + prefix + "'");
        }

        // Extract the part after the prefix
        final String remaining = value.substring(prefix.length());

        // The remaining part should be a valid UUID
        if (remaining == null || remaining.trim().isEmpty()) {
            throw new IllegalArgumentException("ID must have content after the prefix");
        }

        try {
            UUID.fromString(remaining);
        } catch (Exception e) {
            throw new IllegalArgumentException("ID must be in the format '" + prefix + "<UUID>'", e);
        }
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final AbstractId that = (AbstractId) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
