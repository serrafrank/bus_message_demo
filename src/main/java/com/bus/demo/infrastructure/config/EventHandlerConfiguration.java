package com.bus.demo.infrastructure.config;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.domain.events.DomainEvent;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventHandlerConfiguration implements CommandLineRunner {

    private final MessageBus messageBus;

    private final ApplicationContext context;

    @SuppressWarnings("unchecked")
    @Override
    public void run(String... args) {

        // Find all EventHandler beans from ApplicationContext
        Map<String, EventHandler> eventHandlers = context.getBeansOfType(EventHandler.class);

        for (EventHandler<?> handler : eventHandlers.values()) {
            Class<?> eventType = getEventTypeFromHandler(handler);
            if (eventType != null && DomainEvent.class.isAssignableFrom(eventType)) {
                subscribeHandler(eventType, handler);
                log.debug("Registered handler {} for event type {}",
                        handler.getClass().getSimpleName(), eventType.getSimpleName());
            }
        }

        log.debug("All event handlers registered with message bus");
    }

    @SuppressWarnings("unchecked")
    private <T extends DomainEvent> void subscribeHandler(Class<?> eventType, EventHandler<?> handler) {
        Class<T> typedEventType = (Class<T>) eventType;
        EventHandler<T> typedHandler = (EventHandler<T>) handler;
        messageBus.subscribe(typedEventType, typedHandler);
    }

    private Class<?> getEventTypeFromHandler(EventHandler<?> handler) {
        Type[] genericInterfaces = handler.getClass().getGenericInterfaces();

        for (Type genericInterface : genericInterfaces) {
            if (genericInterface instanceof final ParameterizedType parameterizedType
                    && parameterizedType.getRawType().equals(EventHandler.class)) {
                Type[] typeArguments = parameterizedType.getActualTypeArguments();
                if (typeArguments.length > 0 && typeArguments[0] instanceof Class) {
                    return (Class<?>) typeArguments[0];
                }
            }
        }

        return null;
    }
}
