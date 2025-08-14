package com.bus.demo.integration;

import static com.bus.demo.infrastructure.fake.BankAccountTestBuilder.aBankAccount;
import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.events.AbstractDomainEvent;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.messaging.PersistentMessageBus;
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
import org.springframework.transaction.annotation.Transactional;

/**
 * Test to demonstrate transaction separation between event/status tracking and handler business logic.
 * When a handler fails, business transactions should roll back but event/status persistence should remain.
 */
@SpringBootTest
@DisplayName("Transaction Rollback Behavior Tests")
public class TransactionRollbackTest {

    // Test event for transaction rollback testing
    @EqualsAndHashCode(callSuper = true)
    @Value
    @Getter
    public static class AccountTransactionEvent extends AbstractDomainEvent {

        String operationType;

        Money amount;

        public AccountTransactionEvent(final BankAccount aggregate, final String operationType, final Money amount) {
            super(aggregate);
            this.operationType = operationType;
            this.amount = amount;
        }
    }

    @Autowired
    private PersistentMessageBus persistentMessageBus;

    @Autowired
    private EventJpaRepository eventJpaRepository;

    @Autowired
    private EventHandlerStatusJpaRepository handlerStatusRepository;

    @Autowired
    private FakeBankAccountRepository bankAccountRepository;

    private BusinessTransactionFailingHandler failingBusinessHandler;

    private BankAccountId testAccountId;

    private BankAccount testAccount;

    @BeforeEach
    void setUp() {
        // Clean up repositories
        eventJpaRepository.deleteAll();
        handlerStatusRepository.deleteAll();
        bankAccountRepository.deleteAll();

        // Create test account
        final BigDecimal initialAmount = new BigDecimal("1000.00");
        final String currency = "EUR";
        final String ownerName = "Transaction Test User";

        testAccount = aBankAccount()
                .withOwnerName(ownerName)
                .withInitialBalance(initialAmount, currency)
                .build();

        testAccountId = testAccount.aggregateId();
        bankAccountRepository.save(testAccount);

        failingBusinessHandler = new BusinessTransactionFailingHandler();
    }

    @Test
    @DisplayName("Should rollback business transactions but preserve event and status tracking when handler fails")
    void shouldRollbackBusinessTransactionsButPreserveEventAndStatusTracking() {
        // Given
        final Money transactionAmount = Money.of(new BigDecimal("100.00"), "EUR");
        final AccountTransactionEvent event = new AccountTransactionEvent(testAccount, "CREDIT_WITH_FAILURE", transactionAmount);

        // Subscribe the failing handler
        persistentMessageBus.subscribe(AccountTransactionEvent.class, failingBusinessHandler);

        // Verify initial state
        BankAccount accountBeforeTransaction = bankAccountRepository.findById(testAccountId).orElseThrow();
        Money initialBalance = accountBeforeTransaction.getBalance();

        assertThat(eventJpaRepository.findAll()).hasSize(0);
        assertThat(handlerStatusRepository.findAll()).hasSize(0);

        // When

        persistentMessageBus.publish(event);

        // Then - Verify that event was persisted despite handler failure
        List<EventEntity> events = eventJpaRepository.findAll();
        assertThat(events).hasSize(1);

        EventEntity persistedEvent = events.getFirst();
        assertThat(persistedEvent.getEventType()).isEqualTo("AccountTransactionEvent");
        assertThat(persistedEvent.getAggregateId()).isEqualTo(testAccount.aggregateId().toString());

        // Verify that handler status was persisted as ERROR
        List<EventHandlerStatusEntity> handlerStatuses = handlerStatusRepository.findAll();
        assertThat(handlerStatuses).hasSize(1);

        EventHandlerStatusEntity handlerStatus = handlerStatuses.getFirst();
        assertThat(handlerStatus.getHandlerName()).isEqualTo("BusinessTransactionFailingHandler");
        assertThat(handlerStatus.getStatus()).isEqualTo(EventProcessingStatus.ERROR);
        assertThat(handlerStatus.getErrorMessage()).isEqualTo("Business transaction failed after operations");

        // Most importantly: Verify that business transaction was rolled back
        BankAccount accountAfterFailedTransaction = bankAccountRepository.findById(testAccountId).orElseThrow();
        Money finalBalance = accountAfterFailedTransaction.getBalance();

        // The balance should be unchanged because the business transaction was rolled back
        assertThat(finalBalance).isEqualTo(initialBalance);
    }

    /**
     * Handler that performs business operations (modifying bank account balance) and then fails.
     * This simulates a real-world scenario where business logic executes but then fails,
     * requiring the business operations to be rolled back while preserving event/status tracking.
     */
    private class BusinessTransactionFailingHandler implements EventHandler<AccountTransactionEvent> {

        @Override
        @Transactional // This runs in default transaction scope (not REQUIRES_NEW)
        public void handle(AccountTransactionEvent event) {

            // Perform business operations (this should be rolled back when exception occurs)
            BankAccount account = bankAccountRepository.findById(testAccountId).orElseThrow();

            // Simulate business logic - credit the account
            account.credit(event.getAmount());
            bankAccountRepository.save(account);

            // Simulate failure after business operations
            throw new RuntimeException("Business transaction failed after operations");
        }
    }
}