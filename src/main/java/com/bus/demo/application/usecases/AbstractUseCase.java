package com.bus.demo.application.usecases;

import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.domain.entities.AggregateRoot;
import com.bus.demo.domain.events.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Abstract base class for all use cases that provides common functionality
 * for publishing domain events from aggregates.
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractUseCase<REQUEST extends Input, RESPONSE extends Output> implements UseCase<REQUEST, RESPONSE> {

    protected final MessageBus messageBus;

    /**
     * Publishes all domain events from the given aggregate and clears them.
     * This method should be called after saving the aggregate to ensure
     * events are published in the correct order.
     *
     * @param aggregate The aggregate root containing domain events to publish
     */
    protected <AGGREGATE extends AggregateRoot<?>> void publishDomainEvents(final AGGREGATE aggregate) {
        for (final DomainEvent event : aggregate.domainEvents()) {
            log.debug("Publishing event: {}", event);
            messageBus.publish(event);
        }
        aggregate.clearDomainEvents();
    }
}