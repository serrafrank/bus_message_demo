package com.bus.demo.infrastructure.config;

import com.bus.demo.domain.valueobjects.EntityId;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Registry that automatically discovers EntityId implementations through EntityIdProvider beans
 * and maps their prefixes to factory methods
 */
@Slf4j
@Component
public class EntityIdRegistry {

    private final Map<String, EntityIdFactory> prefixToFactoryMap = new HashMap<>();

    private final ApplicationContext applicationContext;

    @Autowired
    public EntityIdRegistry(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @PostConstruct
    public void initialize() {
        discoverEntityIdProviders();
        log.info("EntityIdRegistry initialized with {} EntityId types", prefixToFactoryMap.size());
    }

    /**
     * Creates an EntityId instance from a string value using the appropriate factory
     * based on the prefix.
     *
     * @param value The string value containing prefix + UUID
     * @return EntityId instance of the correct type
     * @throws IllegalArgumentException if no factory is found for the prefix
     */
    public EntityId createFromValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        // Find the factory that can handle this prefix
        for (Map.Entry<String, EntityIdFactory> entry : prefixToFactoryMap.entrySet()) {
            String prefix = entry.getKey();
            if (value.startsWith(prefix)) {
                return entry.getValue().create(value);
            }
        }

        throw new IllegalArgumentException("Unknown EntityId prefix in value: " + value);
    }

    /**
     * Automatically discovers all EntityId providers using Spring's bean discovery
     * and registers their factory methods.
     */
    private void discoverEntityIdProviders() {
        Map<String, EntityIdProvider> providers = applicationContext.getBeansOfType(EntityIdProvider.class);

        for (EntityIdProvider provider : providers.values()) {
            try {
                registerEntityIdProvider(provider);
            } catch (Exception e) {
                log.warn("Could not register EntityIdProvider: {}", provider.getClass().getSimpleName(), e);
            }
        }
    }

    /**
     * Registers an EntityId provider by using its factory method.
     */
    private void registerEntityIdProvider(EntityIdProvider provider) {
        String prefix = provider.getPrefix();

        // Create and register the factory
        EntityIdFactory factory = provider::createFromValue;

        prefixToFactoryMap.put(prefix, factory);
        log.debug("Registered EntityId type: {} with prefix: {}",
                provider.getEntityIdClass().getSimpleName(), prefix);
    }

    /**
     * Functional interface for EntityId factory methods.
     */
    @FunctionalInterface
    private interface EntityIdFactory {

        EntityId create(String value);
    }

    /**
     * For testing - returns the number of registered EntityId types.
     */
    public int getRegisteredTypesCount() {
        return prefixToFactoryMap.size();
    }
}