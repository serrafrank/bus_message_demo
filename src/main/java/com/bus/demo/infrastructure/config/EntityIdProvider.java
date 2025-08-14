package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.EntityId;

/**
 * Interface for EntityId implementations to provide their factory information.
 * This eliminates the need for package scanning by allowing EntityId types
 * to self-register through Spring's bean discovery mechanism.
 */
public interface EntityIdProvider {

    /**
     * Get the prefix that this EntityId type handles.
     *
     * @return The prefix string (e.g., "ACC_", "CUST_")
     */
    String getPrefix();

    /**
     * Create an EntityId instance from the given value.
     *
     * @param value The full string value including prefix
     * @return EntityId instance of the appropriate type
     */
    EntityId createFromValue(String value);

    /**
     * Get the EntityId class that this provider creates.
     *
     * @return The EntityId class
     */
    Class<? extends EntityId> getEntityIdClass();
}