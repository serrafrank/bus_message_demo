package com.bus.demo.infrastructure.repositories;

import com.bus.demo.infrastructure.persistence.entities.EventEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for storing and retrieving published events.
 */
@Repository
public interface EventJpaRepository extends JpaRepository<EventEntity, UUID> {

    /**
     * Finds events by event type.
     *
     * @param eventType The event type to search for
     * @return List of events matching the type
     */
    List<EventEntity> findByEventType(String eventType);

    /**
     * Finds events by aggregate ID.
     *
     * @param aggregateId The aggregate ID to search for
     * @return List of events for the aggregate
     */
    List<EventEntity> findByAggregateId(String aggregateId);
}