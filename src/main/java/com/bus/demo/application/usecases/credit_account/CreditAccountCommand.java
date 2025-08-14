package com.bus.demo.application.usecases.credit_account;

import com.bus.demo.application.usecases.Command;
import com.bus.demo.domain.valueobjects.Money;

/**
 * Command object for the CreditAccountUseCase.
 */
public record CreditAccountCommand(
        String accountId,
        Money amount
) implements Command {
}