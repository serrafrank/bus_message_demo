package com.bus.demo.application.handlers;

import com.bus.demo.application.messaging.EventHandler;
import com.bus.demo.domain.events.AccountCreditedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AccountCreditedEventHandler implements EventHandler<AccountCreditedEvent> {

    @Override
    public void handle(AccountCreditedEvent event) {
        log.debug("Starting to handle AccountCreditedEvent for account: {}", event.getBankAccountId().value());

        log.info("Account credited: {} - Amount: {} {} - Time: {}",
                event.getBankAccountId().value(),
                event.getAmount().amount(),
                event.getAmount().currency(),
                event.getOccurredOn());

        log.debug("Successfully processed AccountCreditedEvent for account: {}", event.getBankAccountId().value());

        // Here you could add additional logic like:
        // - Sending notifications
        // - Updating audit logs
        // - Triggering other business processes
    }
}
