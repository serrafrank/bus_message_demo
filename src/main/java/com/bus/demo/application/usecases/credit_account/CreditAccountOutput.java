package com.bus.demo.application.usecases.credit_account;

import com.bus.demo.application.usecases.Output;
import com.bus.demo.domain.valueobjects.Money;

/**
 * Output object for the CreditAccountUseCase.
 * Contains the new balance after the credit operation.
 */
public record CreditAccountOutput(
        Money newBalance
) implements Output {
}