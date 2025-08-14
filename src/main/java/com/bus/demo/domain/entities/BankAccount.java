package com.bus.demo.domain.entities;

import com.bus.demo.domain.events.AccountCreatedEvent;
import com.bus.demo.domain.events.AccountCreditedEvent;
import com.bus.demo.domain.events.AccountDebitedEvent;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import java.util.Objects;
import lombok.Getter;

@Getter
public class BankAccount extends AggregateRoot<BankAccountId> {

    private Money balance;

    private final String ownerName;

    public BankAccount(final BankAccountId aggregateId, final String ownerName, final Money initialBalance) {
        super(aggregateId);
        if (ownerName == null || ownerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner name cannot be null or empty");
        }
        Objects.requireNonNull(initialBalance, "Initial balance cannot be null");

        this.ownerName = ownerName.trim();
        this.balance = initialBalance;

        addDomainEvent(new AccountCreatedEvent(this));
    }

    public void debit(final Money amount) {
        Objects.requireNonNull(amount, "Amount cannot be null");
        if (!balance.isGreaterThanOrEqual(amount)) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        this.balance = this.balance.subtract(amount);
        addDomainEvent(new AccountDebitedEvent(this, amount));
    }

    public void credit(final Money amount) {
        Objects.requireNonNull(amount, "Amount cannot be null");

        this.balance = this.balance.add(amount);
        addDomainEvent(new AccountCreditedEvent(this, amount));
    }
}
