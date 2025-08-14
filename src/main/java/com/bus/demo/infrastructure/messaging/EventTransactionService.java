package com.bus.demo.infrastructure.messaging;

import com.bus.demo.domain.events.DomainEvent;
import com.bus.demo.infrastructure.persistence.entities.EventEntity;
import com.bus.demo.infrastructure.persistence.entities.EventHandlerStatusEntity;
import com.bus.demo.infrastructure.repositories.EventHandlerStatusJpaRepository;
import com.bus.demo.infrastructure.repositories.EventJpaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for handling event persistence and status tracking with separate transaction boundaries.
 * This service ensures that event and handler status persistence are isolated from handler business logic transactions.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventTransactionService {

    private final EventJpaRepository eventJpaRepository;

    private final EventHandlerStatusJpaRepository handlerStatusRepository;

    private final ObjectMapper objectMapper;

    /**
     * Persists event with REQUIRES_NEW propagation to ensure it's committed regardless of handler transaction outcome.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public EventEntity persistEvent(final DomainEvent event) {
        log.debug("Persisting event with ID: {} in separate transaction", event.getEventId());

        final EventEntity eventEntity = EventEntity.builder()
                .eventId(event.getEventId())
                .eventType(event.getClass().getSimpleName())
                .eventData(serializeEvent(event))
                .occurredOn(event.getOccurredOn())
                .publishedAt(LocalDateTime.now())
                .aggregateId(event.getAggregateId().value())
                .aggregateType(event.getAggregateType())
                .build();

        return eventJpaRepository.save(eventEntity);
    }

    /**
     * Creates handler status with REQUIRES_NEW propagation to ensure it's committed regardless of handler transaction outcome.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createHandlerStatus(final EventEntity eventEntity, final String handlerName) {
        log.debug("Creating handler status for event {} and handler {} in separate transaction",
                eventEntity.getEventId(), handlerName);

        final EventHandlerStatusEntity handlerStatus = new EventHandlerStatusEntity(eventEntity.getEventId(), handlerName);
        handlerStatusRepository.save(handlerStatus);
    }

    /**
     * Updates handler status with REQUIRES_NEW propagation to ensure status is persisted regardless of handler transaction outcome.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateHandlerStatusAsConsumed(final EventHandlerStatusEntity handlerStatus) {
        log.debug("Updating handler status to CONSUMED for event {} and handler {} in separate transaction",
                handlerStatus.getEventId(), handlerStatus.getHandlerName());

        handlerStatus.markAsConsumed();
        handlerStatusRepository.save(handlerStatus);
    }

    /**
     * Updates handler status to error with REQUIRES_NEW propagation to ensure error status is persisted regardless of handler transaction outcome.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateHandlerStatusAsError(final EventHandlerStatusEntity handlerStatus, final Exception exception) {
        log.debug("Updating handler status to ERROR for event {} and handler {} in separate transaction",
                handlerStatus.getEventId(), handlerStatus.getHandlerName());

        handlerStatus.markAsError(exception);
        handlerStatusRepository.save(handlerStatus);
    }

    /**
     * Retrieves handler status by event ID and handler name.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public EventHandlerStatusEntity getHandlerStatus(final java.util.UUID eventId, final String handlerName) {
        return handlerStatusRepository.findByEventIdAndHandlerName(eventId, handlerName)
                .orElseThrow(() -> new RuntimeException("EventHandlerStatusEntity not found with eventId = " + eventId + " and handler name = " + handlerName));
    }

    /**
     * Serializes the event to JSON for storage.
     */
    private String serializeEvent(final DomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize event", e);
        }
    }
}