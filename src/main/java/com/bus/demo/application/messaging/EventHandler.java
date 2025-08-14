package com.bus.demo.application.messaging;

import com.bus.demo.domain.events.DomainEvent;

@FunctionalInterface
public interface EventHandler<T extends DomainEvent> {

    void handle(T event);
}