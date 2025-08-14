package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.credit_account.CreditAccountCommand;
import com.bus.demo.application.usecases.credit_account.CreditAccountOutput;
import com.bus.demo.application.usecases.credit_account.CreditAccountUseCase;
import com.bus.demo.domain.valueobjects.Money;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;
import java.math.BigDecimal;

public class CreditAccountWhenStage extends Stage<CreditAccountWhenStage> {

    @ExpectedScenarioState
    private CreditAccountUseCase useCase;

    @ProvidedScenarioState
    private CreditAccountCommand command;

    @ProvidedScenarioState
    private CreditAccountOutput result;

    @ProvidedScenarioState
    private Exception thrownException;

    public CreditAccountWhenStage crediting_account_$_with_amount_$_and_currency_$(String accountId, BigDecimal amount, String currency) {
        Money money = Money.of(amount, currency);
        command = new CreditAccountCommand(accountId, money);
        result = useCase.execute(command);
        return this;
    }

    public CreditAccountWhenStage attempting_to_credit_account_$_with_amount_$_and_currency_$(String accountId, BigDecimal amount, String currency) {
        Money money = Money.of(amount, currency);
        command = new CreditAccountCommand(accountId, money);
        try {
            result = useCase.execute(command);
        } catch (Exception e) {
            thrownException = e;
        }
        return this;
    }
}
