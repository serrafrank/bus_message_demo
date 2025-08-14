package com.bus.demo.domain.events;

import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Value;

@EqualsAndHashCode(callSuper = true)
@Value
@Getter
public class AccountCreatedEvent extends AbstractDomainEvent {

    BankAccountId bankAccountId;

    Money amount;

    String ownerName;

    public AccountCreatedEvent(final BankAccount aggregate) {
        super(aggregate);
        this.bankAccountId = aggregate.aggregateId();
        this.amount = aggregate.getBalance();
        this.ownerName = aggregate.getOwnerName();
    }
}

