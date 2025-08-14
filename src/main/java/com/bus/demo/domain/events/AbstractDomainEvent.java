package com.bus.demo.domain.events;

import com.bus.demo.domain.entities.AggregateRoot;
import com.bus.demo.domain.valueobjects.EntityId;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;

/**
 * Abstract base class for domain events that provides default values for common event properties.
 * Sets event id, type, occurredOn timestamp, and creator automatically.
 */
@Getter
public abstract class AbstractDomainEvent implements DomainEvent {

    private final UUID eventId;

    private final String eventType;

    private final LocalDateTime occurredOn;

    private final String aggregateType;

    private final EntityId aggregateId;

    protected AbstractDomainEvent(AggregateRoot<?> aggregate) {
        this.eventId = UUID.randomUUID();
        this.eventType = this.getClass().getSimpleName();
        this.occurredOn = LocalDateTime.now();
        this.aggregateType = aggregate.getClass().getSimpleName();
        this.aggregateId = aggregate.aggregateId();
    }
}