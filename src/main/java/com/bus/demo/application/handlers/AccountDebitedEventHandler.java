package com.bus.demo.application.handlers;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.domain.events.AccountDebitedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AccountDebitedEventHandler implements EventHandler<AccountDebitedEvent> {

    @Override
    public void handle(AccountDebitedEvent event) {
        log.debug("Starting to handle AccountDebitedEvent for account: {}", event.getBankAccountId().value());

        log.info("Account debited: {} - Amount: {} {} - Time: {}",
                event.getBankAccountId().value(),
                event.getAmount().amount(),
                event.getAmount().currency(),
                event.getOccurredOn());

        log.debug("Successfully processed AccountDebitedEvent for account: {}", event.getBankAccountId().value());

        // Here you could add additional logic like:
        // - Sending notifications
        // - Updating audit logs
        // - Triggering other business processes
    }
}
