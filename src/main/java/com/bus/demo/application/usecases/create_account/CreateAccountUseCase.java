package com.bus.demo.application.usecases.create_account;

import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.application.usecases.AbstractUseCase;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.repositories.BankAccountRepository;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;

public class CreateAccountUseCase extends AbstractUseCase<CreateAccountCommand, CreateAccountOutput> {

    private final BankAccountRepository bankAccountRepository;

    public CreateAccountUseCase(final MessageBus messageBus, final BankAccountRepository bankAccountRepository) {
        super(messageBus);
        this.bankAccountRepository = bankAccountRepository;
    }

    @Override
    public CreateAccountOutput execute(final CreateAccountCommand command) {
        final Money initialMoney = Money.of(command.initialBalance(), command.currency());
        final BankAccount account = new BankAccount(BankAccountId.generate(), command.ownerName(), initialMoney);

        bankAccountRepository.save(account);
        publishDomainEvents(account);

        return new CreateAccountOutput(account);
    }
}
