package com.bus.demo.infrastructure.messaging;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.domain.events.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for executing event handlers in their own transaction context.
 * This service ensures that handler business logic runs in a separate transaction
 * that can be rolled back independently of event and status persistence.
 */
@Slf4j
@Service
public class HandlerExecutionService {

    /**
     * Executes the handler in a separate transaction that can be rolled back
     * without affecting event and status persistence.
     * Uses REQUIRES_NEW to ensure complete isolation from parent transactions.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T extends DomainEvent> void executeHandler(EventHandler<T> handler, T event) {
        log.debug("Executing handler {} for event {} in separate transaction",
                handler.getClass().getSimpleName(), event.getClass().getSimpleName());

        handler.handle(event);

        log.debug("Handler {} successfully executed for event {}",
                handler.getClass().getSimpleName(), event.getClass().getSimpleName());
    }
}