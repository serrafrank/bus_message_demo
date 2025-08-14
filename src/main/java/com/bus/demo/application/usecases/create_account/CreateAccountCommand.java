package com.bus.demo.application.usecases.create_account;

import com.bus.demo.application.usecases.Command;
import java.math.BigDecimal;

/**
 * Command object for the CreateAccountUseCase.
 */
public record CreateAccountCommand(
        String ownerName,
        BigDecimal initialBalance,
        String currency
) implements Command {
}