package com.bus.demo.domain.entities;

import com.bus.demo.domain.events.DomainEvent;
import com.bus.demo.domain.valueobjects.AbstractId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class AggregateRoot<ENTITY_ID extends AbstractId> {

    protected final ENTITY_ID aggregateId;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected AggregateRoot(final ENTITY_ID aggregateId) {
        this.aggregateId = Objects.requireNonNull(aggregateId, "Aggregate Id cannot be null");
    }

    public ENTITY_ID aggregateId() {
        return aggregateId;
    }

    protected void addDomainEvent(final DomainEvent event) {
        this.domainEvents.add(event);
    }

    public List<DomainEvent> domainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }
}
