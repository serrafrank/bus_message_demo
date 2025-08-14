package com.bus.demo.domain.events;

import com.bus.demo.domain.valueobjects.EntityId;
import java.time.LocalDateTime;
import java.util.UUID;

public interface DomainEvent {

    UUID getEventId();

    String getEventType();

    LocalDateTime getOccurredOn();

    EntityId getAggregateId();

    String getAggregateType();
}