package com.bus.demo.infrastructure.fake;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.domain.events.DomainEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeMessageBus implements MessageBus {

    private final List<DomainEvent> publishedEvents = new ArrayList<>();

    private final Map<Class<? extends DomainEvent>, List<EventHandler<? extends DomainEvent>>> handlers = new HashMap<>();

    private boolean shouldThrowException = false;

    private String exceptionMessage = "MessageBus error";

    @SuppressWarnings("unchecked")
    @Override
    public void publish(DomainEvent event) {
        if (shouldThrowException) {
            throw new RuntimeException(exceptionMessage);
        }
        publishedEvents.add(event);

        // Optionally trigger handlers if they are registered
        Class<? extends DomainEvent> eventType = event.getClass();
        List<EventHandler<? extends DomainEvent>> eventHandlers = handlers.get(eventType);
        if (eventHandlers != null) {
            eventHandlers.forEach(handler -> {
                try {
                    @SuppressWarnings("unchecked")
                    EventHandler<DomainEvent> typedHandler = (EventHandler<DomainEvent>) handler;
                    typedHandler.handle(event);
                } catch (Exception e) {
                    // Silently catch exceptions but don't fail the test
                }
            });
        }
    }

    @Override
    public <T extends DomainEvent> void subscribe(Class<T> eventType, EventHandler<T> handler) {
        handlers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler);
    }

    @Override
    public <T extends DomainEvent> boolean unsubscribe(Class<T> eventType, EventHandler<T> handler) {
        List<EventHandler<? extends DomainEvent>> eventHandlers = handlers.get(eventType);
        if (eventHandlers != null) {
            eventHandlers.remove(handler);
            if (eventHandlers.isEmpty()) {
                handlers.remove(eventType);
            }
        }
        return false;
    }

    // Test helper methods
    public void reset() {
        publishedEvents.clear();
        handlers.clear();
        shouldThrowException = false;
        exceptionMessage = "MessageBus error";
    }

    public void simulateException(String message) {
        this.shouldThrowException = true;
        this.exceptionMessage = message;
    }

    public void stopSimulatingException() {
        this.shouldThrowException = false;
    }

    public List<DomainEvent> getPublishedEvents() {
        return new ArrayList<>(publishedEvents);
    }

    public int getPublishedEventCount() {
        return publishedEvents.size();
    }

    public <T extends DomainEvent> List<T> getPublishedEventsOfType(Class<T> eventType) {
        return publishedEvents.stream()
                .filter(eventType::isInstance)
                .map(eventType::cast)
                .toList();
    }

    public <T extends DomainEvent> boolean wasEventPublished(Class<T> eventType) {
        return publishedEvents.stream()
                .anyMatch(eventType::isInstance);
    }

    public boolean wasAnyEventPublished() {
        return !publishedEvents.isEmpty();
    }

    public DomainEvent getLastPublishedEvent() {
        if (publishedEvents.isEmpty()) {
            return null;
        }
        return publishedEvents.get(publishedEvents.size() - 1);
    }
}
