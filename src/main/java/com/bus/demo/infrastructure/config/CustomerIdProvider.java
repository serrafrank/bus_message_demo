package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.CustomerId;
import com.bus.demo.domain.valueobjects.EntityId;
import org.springframework.stereotype.Component;

/**
 * Provider for CustomerId that enables interface-based registration
 * instead of package scanning.
 */
@Component
public class CustomerIdProvider implements EntityIdProvider {

    @Override
    public String getPrefix() {
        return CustomerId.PREFIX;
    }

    @Override
    public EntityId createFromValue(String value) {
        return CustomerId.of(value);
    }

    @Override
    public Class<? extends EntityId> getEntityIdClass() {
        return CustomerId.class;
    }
}