package com.bus.demo.application.usecases.debit_account;

import com.bus.demo.application.usecases.Command;
import com.bus.demo.domain.valueobjects.Money;

/**
 * Command object for the DebitAccountUseCase.
 */
public record DebitAccountCommand(
        String accountId,
        Money amount
) implements Command {
}