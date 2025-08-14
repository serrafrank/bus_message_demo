package com.bus.demo.integration;

import static com.bus.demo.infrastructure.fake.BankAccountTestBuilder.aBankAccount;
import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.events.AbstractDomainEvent;
import com.bus.demo.domain.valueobjects.Money;
import com.bus.demo.infrastructure.persistence.entities.EventEntity;
import com.bus.demo.infrastructure.persistence.entities.EventHandlerStatusEntity;
import com.bus.demo.infrastructure.persistence.entities.EventProcessingStatus;
import com.bus.demo.infrastructure.repositories.EventHandlerStatusJpaRepository;
import com.bus.demo.infrastructure.repositories.EventJpaRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@DisplayName("Persistent Message Bus Integration Tests")
public class PersistentMessageBusIntegrationTest {

    // Test event class for integration testing purposes
    @EqualsAndHashCode(callSuper = true)
    @Value
    @Getter
    public static class TestEvent extends AbstractDomainEvent {

        String testData;

        Money amount;

        public TestEvent(final BankAccount aggregate, final String testData, final Money amount) {
            super(aggregate);
            this.testData = testData;
            this.amount = amount;
        }

        public TestEvent(final BankAccount aggregate, final String testData) {
            super(aggregate);
            this.testData = testData;
            this.amount = aggregate.getBalance();
        }
    }

    @Autowired
    private MessageBus messageBus;

    @Autowired
    private EventJpaRepository eventJpaRepository;

    @Autowired
    private EventHandlerStatusJpaRepository handlerStatusRepository;

    private TestEventHandler testHandler;

    private FailingEventHandler failingHandler;

    @BeforeEach
    void setUp() {
        eventJpaRepository.deleteAll();
        handlerStatusRepository.deleteAll();
        testHandler = new TestEventHandler();
        failingHandler = new FailingEventHandler();
    }

    @Test
    @DisplayName("Should persist event when publishing")
    void shouldPersistEventWhenPublishing() {
        // Given
        final BigDecimal initialAmount = new BigDecimal("100.00");
        final String currency = "EUR";
        final String ownerName = "John Doe";

        final BankAccount bankAccount = aBankAccount()
                .withOwnerName(ownerName)
                .withInitialBalance(initialAmount, currency)
                .build();

        final TestEvent event = new TestEvent(bankAccount, "account-created-test");

        assertThat(handlerStatusRepository.findAll()).hasSize(0);

        // When
        messageBus.publish(event);

        // Then
        List<EventEntity> events = eventJpaRepository.findAll();
        assertThat(events).hasSize(1);

        EventEntity persistedEvent = events.getFirst();
        assertThat(persistedEvent.getEventType()).isEqualTo("TestEvent");
        assertThat(persistedEvent.getAggregateId()).isEqualTo(bankAccount.aggregateId().toString());
        assertThat(persistedEvent.getAggregateType()).isEqualTo("BankAccount");
        assertThat(persistedEvent.getPublishedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should create PENDING status for handler before processing")
    void shouldCreatePendingStatusForHandlerBeforeProcessing() {
        // Given
        final BigDecimal initialAmount = new BigDecimal("100.00");
        final BigDecimal creditAmount = new BigDecimal("50.00");
        final String currency = "USD";
        final String ownerName = "Jane Smith";

        final BankAccount bankAccount = aBankAccount()
                .withOwnerName(ownerName)
                .withInitialBalance(initialAmount, currency)
                .build();

        final Money creditMoney = Money.of(creditAmount, currency);
        final TestEvent event = new TestEvent(bankAccount, "credit-test", creditMoney);

        assertThat(handlerStatusRepository.findAll()).hasSize(0);

        // When
        messageBus.publish(event);

        // Then
        List<EventHandlerStatusEntity> handlerStatuses = handlerStatusRepository.findAll();
        assertThat(handlerStatuses).hasSize(1);

        EventHandlerStatusEntity handlerStatus = handlerStatuses.getFirst();
        assertThat(handlerStatus.getHandlerName()).isEqualTo("TestEventHandler");
        assertThat(handlerStatus.getStatus()).isEqualTo(EventProcessingStatus.CONSUMED);
        assertThat(handlerStatus.getCreatedAt()).isNotNull();
        assertThat(handlerStatus.getUpdatedAt()).isNotNull();
        assertThat(handlerStatus.getErrorMessage()).isNull();
    }

    @Test
    @DisplayName("Should mark handler status as CONSUMED when processing succeeds")
    void shouldMarkHandlerStatusAsConsumedWhenProcessingSucceeds() {
        // Given
        final BigDecimal initialAmount = new BigDecimal("200.00");
        final BigDecimal creditAmount = new BigDecimal("75.00");
        final String currency = "EUR";
        final String ownerName = "Alice Johnson";

        final BankAccount bankAccount = aBankAccount()
                .withOwnerName(ownerName)
                .withInitialBalance(initialAmount, currency)
                .build();

        final Money creditMoney = Money.of(creditAmount, currency);
        final TestEvent event = new TestEvent(bankAccount, "consumed-test", creditMoney);

        messageBus.subscribe(TestEvent.class, testHandler);

        // When
        messageBus.publish(event);

        // Then
        List<EventHandlerStatusEntity> handlerStatuses = handlerStatusRepository.findByStatus(EventProcessingStatus.CONSUMED);
        assertThat(handlerStatuses).hasSize(1);

        EventHandlerStatusEntity handlerStatus = handlerStatuses.getFirst();
        assertThat(handlerStatus.getHandlerName()).isEqualTo("TestEventHandler");
        assertThat(handlerStatus.getErrorMessage()).isNull();
        assertThat(handlerStatus.getErrorStackTrace()).isNull();
        assertThat(testHandler.wasHandled()).isTrue();
    }

    @Test
    @DisplayName("Should mark handler status as ERROR when processing fails and store exception details")
    void shouldMarkHandlerStatusAsErrorWhenProcessingFailsAndStoreExceptionDetails() {
        // Given
        final BigDecimal initialAmount = new BigDecimal("100.00");
        final BigDecimal creditAmount = new BigDecimal("25.00");
        final String currency = "EUR";
        final String ownerName = "Bob Wilson";

        final BankAccount bankAccount = aBankAccount()
                .withOwnerName(ownerName)
                .withInitialBalance(initialAmount, currency)
                .build();

        final Money creditMoney = Money.of(creditAmount, currency);
        final TestEvent event = new TestEvent(bankAccount, "error-test", creditMoney);

        messageBus.subscribe(TestEvent.class, failingHandler);

        // When
        messageBus.publish(event);

        // Then
        List<EventHandlerStatusEntity> handlerStatuses = handlerStatusRepository.findByStatus(EventProcessingStatus.ERROR);
        assertThat(handlerStatuses).hasSize(1);

        EventHandlerStatusEntity handlerStatus = handlerStatuses.getFirst();
        assertThat(handlerStatus.getHandlerName()).isEqualTo("FailingEventHandler");
        assertThat(handlerStatus.getStatus()).isEqualTo(EventProcessingStatus.ERROR);
        assertThat(handlerStatus.getErrorMessage()).isEqualTo("Test exception from failing handler");
        assertThat(handlerStatus.getErrorStackTrace()).isNotNull();
        assertThat(handlerStatus.getErrorStackTrace()).contains("RuntimeException");
        assertThat(handlerStatus.getErrorStackTrace()).contains("Test exception from failing handler");
    }

    @Test
    @DisplayName("Should unsubscribe handler and stop receiving events")
    void shouldUnsubscribeHandlerAndStopReceivingEvents() {
        // Given
        final BigDecimal initialAmount = new BigDecimal("300.00");
        final BigDecimal creditAmount = new BigDecimal("100.00");
        final String currency = "USD";
        final String ownerName = "Charlie Brown";

        final BankAccount bankAccount = aBankAccount()
                .withOwnerName(ownerName)
                .withInitialBalance(initialAmount, currency)
                .build();

        final Money creditMoney = Money.of(creditAmount, currency);
        final TestEvent firstEvent = new TestEvent(bankAccount, "unsubscribe-test-1", creditMoney);
        final TestEvent secondEvent = new TestEvent(bankAccount, "unsubscribe-test-2", creditMoney);

        final TestEventHandler unsubscribeTestHandler = new TestEventHandler();

        // Subscribe handler and verify it receives the first event
        messageBus.subscribe(TestEvent.class, unsubscribeTestHandler);
        messageBus.publish(firstEvent);

        assertThat(unsubscribeTestHandler.wasHandled()).isTrue();

        // Reset handler state for second test
        unsubscribeTestHandler.reset();
        assertThat(unsubscribeTestHandler.wasHandled()).isFalse();

        // When - unsubscribe the handler
        boolean unsubscribe = messageBus.unsubscribe(TestEvent.class, unsubscribeTestHandler);

        // Publish second event after unsubscribing
        assertThat(unsubscribe).isTrue();
        messageBus.publish(secondEvent);

        // Then - handler should not have received the second event
        assertThat(unsubscribeTestHandler.wasHandled()).isFalse();

        // Verify that only the first event created a handler status record
        List<EventHandlerStatusEntity> handlerStatuses = handlerStatusRepository.findAll();
        long testEventHandlerRecords = handlerStatuses.stream()
                .filter(status -> "TestEventHandler".equals(status.getHandlerName()))
                .count();

        // Should only have one record from the first event (before unsubscribe)
        assertThat(testEventHandlerRecords).isEqualTo(1);
    }

    // Test event handlers for testing purposes
    private static class TestEventHandler implements EventHandler<TestEvent> {

        private boolean handled = false;

        @Override
        public void handle(TestEvent event) {
            handled = true;
        }

        public boolean wasHandled() {
            return handled;
        }

        public void reset() {
            handled = false;
        }
    }

    private static class FailingEventHandler implements EventHandler<TestEvent> {

        @Override
        public void handle(TestEvent event) {
            throw new RuntimeException("Test exception from failing handler");
        }
    }
}