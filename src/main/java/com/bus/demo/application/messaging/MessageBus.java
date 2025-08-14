package com.bus.demo.application.messaging;

import com.bus.demo.domain.events.DomainEvent;

public interface MessageBus {

    void publish(DomainEvent event);

    <T extends DomainEvent> void subscribe(Class<T> eventType, EventHandler<T> handler);

    <T extends DomainEvent> boolean unsubscribe(Class<T> eventType, EventHandler<T> handler);
}
