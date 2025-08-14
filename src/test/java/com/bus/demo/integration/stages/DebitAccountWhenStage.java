package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.debit_account.DebitAccountCommand;
import com.bus.demo.application.usecases.debit_account.DebitAccountOutput;
import com.bus.demo.application.usecases.debit_account.DebitAccountUseCase;
import com.bus.demo.domain.valueobjects.Money;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;
import java.math.BigDecimal;

public class DebitAccountWhenStage extends Stage<DebitAccountWhenStage> {

    @ExpectedScenarioState
    private DebitAccountUseCase useCase;

    @ProvidedScenarioState
    private DebitAccountCommand command;

    @ProvidedScenarioState
    private DebitAccountOutput result;

    @ProvidedScenarioState
    private Exception thrownException;

    public DebitAccountWhenStage debiting_account_$_with_amount_$_and_currency_$(String accountId, BigDecimal amount, String currency) {
        Money debitAmount = Money.of(amount, currency);
        command = new DebitAccountCommand(accountId, debitAmount);
        result = useCase.execute(command);
        return this;
    }

    public DebitAccountWhenStage attempting_to_debit_account_$_with_amount_$_and_currency_$(String accountId, BigDecimal amount, String currency) {
        Money debitAmount = Money.of(amount, currency);
        command = new DebitAccountCommand(accountId, debitAmount);
        try {
            result = useCase.execute(command);
        } catch (Exception e) {
            thrownException = e;
        }
        return this;
    }
}