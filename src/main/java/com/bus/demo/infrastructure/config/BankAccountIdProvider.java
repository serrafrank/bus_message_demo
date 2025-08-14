package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.EntityId;
import org.springframework.stereotype.Component;

/**
 * Provider for BankAccountId that enables interface-based registration
 * instead of package scanning.
 */
@Component
public class BankAccountIdProvider implements EntityIdProvider {

    @Override
    public String getPrefix() {
        return BankAccountId.PREFIX;
    }

    @Override
    public EntityId createFromValue(String value) {
        return BankAccountId.of(value);
    }

    @Override
    public Class<? extends EntityId> getEntityIdClass() {
        return BankAccountId.class;
    }
}