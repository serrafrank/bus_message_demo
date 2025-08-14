package com.bus.demo.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity to track the processing status of events by specific handlers.
 */
@Entity
@Table(name = "event_handler_status")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventHandlerStatusEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "handler_name", nullable = false)
    private String handlerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EventProcessingStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "error_stack_trace", columnDefinition = "TEXT")
    private String errorStackTrace;

    public EventHandlerStatusEntity(UUID eventId, String handlerName) {
        this.eventId = eventId;
        this.handlerName = handlerName;
        this.status = EventProcessingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void markAsConsumed() {
        this.status = EventProcessingStatus.CONSUMED;
        this.updatedAt = LocalDateTime.now();
        this.errorMessage = null;
        this.errorStackTrace = null;
    }

    public void markAsError(Exception exception) {
        this.status = EventProcessingStatus.ERROR;
        this.updatedAt = LocalDateTime.now();
        this.errorMessage = exception.getMessage();
        this.errorStackTrace = getStackTrace(exception);
    }

    private String getStackTrace(Exception exception) {
        final StringWriter sw = new StringWriter();
        final PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        return sw.toString();
    }
}