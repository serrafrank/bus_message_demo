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
public class AccountCreditedEvent extends AbstractDomainEvent {

    BankAccountId bankAccountId;

    Money amount;

    public AccountCreditedEvent(final BankAccount aggregate, final Money amount) {
        super(aggregate);
        this.bankAccountId = aggregate.aggregateId();
        this.amount = amount;
    }
}
