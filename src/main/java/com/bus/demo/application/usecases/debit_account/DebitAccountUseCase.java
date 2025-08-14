package com.bus.demo.application.usecases.debit_account;

import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.application.usecases.AbstractUseCase;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.repositories.BankAccountRepository;
import com.bus.demo.domain.valueobjects.BankAccountId;

public class DebitAccountUseCase extends AbstractUseCase<DebitAccountCommand, DebitAccountOutput> {

    private final BankAccountRepository bankAccountRepository;

    public DebitAccountUseCase(final MessageBus messageBus, final BankAccountRepository bankAccountRepository) {
        super(messageBus);
        this.bankAccountRepository = bankAccountRepository;
    }

    @Override
    public DebitAccountOutput execute(final DebitAccountCommand command) {
        final BankAccountId id = BankAccountId.of(command.accountId());

        final BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + command.accountId()));

        account.debit(command.amount());
        bankAccountRepository.save(account);

        // Publish all domain events
        publishDomainEvents(account);

        // Return the new balance
        return new DebitAccountOutput(account.getBalance());
    }
}
