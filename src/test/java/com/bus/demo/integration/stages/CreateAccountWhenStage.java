package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.create_account.CreateAccountCommand;
import com.bus.demo.application.usecases.create_account.CreateAccountOutput;
import com.bus.demo.application.usecases.create_account.CreateAccountUseCase;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;
import java.math.BigDecimal;

public class CreateAccountWhenStage extends Stage<CreateAccountWhenStage> {

    @ExpectedScenarioState
    private CreateAccountUseCase useCase;

    @ProvidedScenarioState
    private CreateAccountCommand command;

    @ProvidedScenarioState
    private CreateAccountOutput result;

    @ProvidedScenarioState
    private Exception thrownException;

    public CreateAccountWhenStage creating_an_account_with_owner_$_initial_balance_$_and_currency_$(String ownerName, BigDecimal initialBalance, String currency) {
        command = new CreateAccountCommand(ownerName, initialBalance, currency);
        result = useCase.execute(command);
        return this;
    }

    public CreateAccountWhenStage attempting_to_create_an_account_with_owner_$_initial_balance_$_and_currency_$(String ownerName, BigDecimal initialBalance, String currency) {
        command = new CreateAccountCommand(ownerName, initialBalance, currency);
        try {
            result = useCase.execute(command);
        } catch (Exception e) {
            thrownException = e;
        }
        return this;
    }
}
