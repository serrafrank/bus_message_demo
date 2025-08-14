package com.bus.demo.application.usecases.get_account;

import com.bus.demo.application.usecases.Output;
import com.bus.demo.domain.entities.BankAccount;
import java.math.BigDecimal;

/**
 * Output object for the GetAccountUseCase.
 */
public record GetAccountOutput(
        String accountId,
        String ownerName,
        BigDecimal balance,
        String currency
) implements Output {

    public GetAccountOutput(BankAccount account) {
        this(
                account.aggregateId().value(),
                account.getOwnerName(),
                account.getBalance().getNumberStripped(),
                account.getBalance().currency()
        );
    }
}