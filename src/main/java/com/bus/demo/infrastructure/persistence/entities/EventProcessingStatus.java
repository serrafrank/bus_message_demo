package com.bus.demo.infrastructure.persistence.entities;

/**
 * Enumeration representing the processing status of an event by a specific handler.
 */
public enum EventProcessingStatus {
    /**
     * Event is waiting to be processed by the handler
     */
    PENDING,

    /**
     * Event has been successfully processed by the handler
     */
    CONSUMED,

    /**
     * Event processing failed with an error
     */
    ERROR
}