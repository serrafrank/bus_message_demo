package com.bus.demo.infrastructure.repositories;

import com.bus.demo.infrastructure.persistence.entities.EventHandlerStatusEntity;
import com.bus.demo.infrastructure.persistence.entities.EventProcessingStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for storing and retrieving event handler processing status.
 */
@Repository
public interface EventHandlerStatusJpaRepository extends JpaRepository<EventHandlerStatusEntity, UUID> {

    /**
     * Finds handler status by event ID and handler name.
     *
     * @param eventId The event ID
     * @param handlerName The handler name
     * @return Optional containing the status if found
     */
//    @Query("SELECT ehs FROM EventHandlerStatusEntity ehs WHERE ehs.eventId = ?1 AND ehs.handlerName = ?2 ORDER BY ehs.version DESC LIMIT 1")
    Optional<EventHandlerStatusEntity> findByEventIdAndHandlerName(UUID eventId, String handlerName);

    /**
     * Finds all handler statuses for a specific event.
     *
     * @param eventId The event ID
     * @return List of handler statuses for the event
     */
    List<EventHandlerStatusEntity> findByEventId(UUID eventId);

    /**
     * Finds handler statuses by processing status.
     *
     * @param status The processing status
     * @return List of handler statuses with the specified status
     */
    List<EventHandlerStatusEntity> findByStatus(EventProcessingStatus status);

    /**
     * Finds all handler statuses for a specific handler.
     *
     * @param handlerName The handler name
     * @return List of statuses for the handler
     */
    List<EventHandlerStatusEntity> findByHandlerName(String handlerName);
}