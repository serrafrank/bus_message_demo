package com.bus.demo.application.usecases.debit_account;

import com.bus.demo.application.usecases.Output;
import com.bus.demo.domain.valueobjects.Money;

/**
 * Output object for the DebitAccountUseCase.
 * Contains the new balance after the debit operation.
 */
public record DebitAccountOutput(
        Money newBalance
) implements Output {
}