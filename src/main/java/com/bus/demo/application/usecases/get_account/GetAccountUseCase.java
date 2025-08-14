package com.bus.demo.application.usecases.get_account;

import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.application.usecases.AbstractUseCase;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.repositories.BankAccountRepository;
import com.bus.demo.domain.valueobjects.BankAccountId;

public class GetAccountUseCase extends AbstractUseCase<GetAccountQuery, GetAccountOutput> {

    private final BankAccountRepository bankAccountRepository;

    public GetAccountUseCase(final MessageBus messageBus, final BankAccountRepository bankAccountRepository) {
        super(messageBus);
        this.bankAccountRepository = bankAccountRepository;
    }

    @Override
    public GetAccountOutput execute(final GetAccountQuery query) {
        final BankAccountId id = BankAccountId.of(query.accountId());

        final BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + query.accountId()));

        return new GetAccountOutput(account);
    }
}
