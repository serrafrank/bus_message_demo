package com.bus.demo.infrastructure.messaging;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.domain.events.DomainEvent;
import com.bus.demo.infrastructure.persistence.entities.EventEntity;
import com.bus.demo.infrastructure.persistence.entities.EventHandlerStatusEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Persistent implementation of MessageBus that stores events and tracks handler processing status.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PersistentMessageBus implements MessageBus {

    private final EventTransactionService eventTransactionService;

    private final HandlerExecutionService handlerExecutionService;

    private final Map<Class<? extends DomainEvent>, Set<EventHandler<? extends DomainEvent>>> handlers = new HashMap<>();

    @SuppressWarnings("unchecked")
    @Override
    public void publish(final DomainEvent event) {
        log.debug("Publishing event: {}", event);

        // 1. First, persist the event with relevant information using separate transaction
        final EventEntity eventEntity = eventTransactionService.persistEvent(event);

        // 2. Get handlers for this event type
        final Class<? extends DomainEvent> eventType = event.getClass();
        final Set<EventHandler<? extends DomainEvent>> eventHandlers = handlers.getOrDefault(eventType, Set.of());

        if (!eventHandlers.isEmpty()) {

            // 3. For each handler, create a PENDING status before processing using separate transaction
            eventHandlers.forEach(handler -> eventTransactionService.createHandlerStatus(eventEntity, getHandlerName(handler)));

            // 4. Process the event and update status accordingly (asynchronously)
            eventHandlers.forEach(handler -> handleEventWithTrackingAsync(event, (EventHandler<DomainEvent>) handler));
        } else {
            log.debug("No handlers registered for event type: {}", eventType.getSimpleName());
        }
    }

    @Override
    public <T extends DomainEvent> void subscribe(final Class<T> eventType, EventHandler<T> handler) {
        log.debug("Subscribing handler {} for event type: {}", getHandlerName(handler), eventType.getSimpleName());
        final Set<EventHandler<? extends DomainEvent>> filteredHanders = handlers.computeIfAbsent(eventType, k -> new HashSet<>());
        if (filteredHanders.stream().noneMatch(h -> getHandlerName(h).equals(getHandlerName(handler)))) {
            filteredHanders.add(handler);
        } else {
            log.debug("Handler {} already subscribed for event type: {}", getHandlerName(handler), eventType.getSimpleName());
        }
    }

    @Override
    public <T extends DomainEvent> boolean unsubscribe(final Class<T> eventType, final EventHandler<T> handler) {
        final String handlerName = getHandlerName(handler);
        log.debug("Unsubscribing handler {} for event type: {}", getHandlerName(handler), eventType.getSimpleName());

        final AtomicBoolean unsuscibed = new AtomicBoolean(false);
        handlers.computeIfPresent(eventType, (k, v) -> {
            // Use name-based removal to match subscribe logic
            unsuscibed.set(v.removeIf(h -> getHandlerName(h).equals(handlerName)));
            return v;
        });

        if (unsuscibed.get()) {
            log.debug("Successfully unsubscribed handler {} for event type: {}", handlerName, eventType.getSimpleName());
        } else {
            log.debug("Handler {} was not found for event type: {}", handlerName, eventType.getSimpleName());
        }

        return unsuscibed.get();
    }

    /**
     * Handles an event with tracking asynchronously using virtual threads, updating the handler status based on the result.
     */
    @Async("virtualThreadExecutor")
    protected CompletableFuture<Void> handleEventWithTrackingAsync(final DomainEvent event, final EventHandler<DomainEvent> handler) {
        final String handlerName = getHandlerName(handler);

        try {
            final EventHandlerStatusEntity eventHandlerStatusEntity = eventTransactionService.getHandlerStatus(event.getEventId(), handlerName);

            log.debug("Processing event {} with handler {} asynchronously", event.getClass().getSimpleName(), eventHandlerStatusEntity.getHandlerName());
            handlerExecutionService.executeHandler(handler, event);

            // Mark as successfully consumed using separate transaction
            eventTransactionService.updateHandlerStatusAsConsumed(eventHandlerStatusEntity);
            log.debug("Event {} successfully processed by handler {}", event.getClass().getSimpleName(), eventHandlerStatusEntity.getHandlerName());

            return CompletableFuture.completedFuture(null);
        } catch (Exception exception) {
            log.error("Error handling event {} with handler {}: {}",
                    event.getClass().getSimpleName(), handlerName, exception.getMessage());

            try {
                final EventHandlerStatusEntity eventHandlerStatusEntity = eventTransactionService.getHandlerStatus(event.getEventId(), handlerName);
                // Mark as error and store exception details using separate transaction
                eventTransactionService.updateHandlerStatusAsError(eventHandlerStatusEntity, exception);
            } catch (Exception statusUpdateException) {
                log.error("Failed to update handler status to ERROR: {}", statusUpdateException.getMessage());
            }

            return CompletableFuture.failedFuture(exception);
        }
    }

    /**
     * Extracts the handler name from the handler instance.
     */
    private String getHandlerName(final EventHandler<? extends DomainEvent> handler) {
        return handler.getClass().getSimpleName();
    }
}