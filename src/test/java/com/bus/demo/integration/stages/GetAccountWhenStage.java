package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.get_account.GetAccountOutput;
import com.bus.demo.application.usecases.get_account.GetAccountQuery;
import com.bus.demo.application.usecases.get_account.GetAccountUseCase;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;

public class GetAccountWhenStage extends Stage<GetAccountWhenStage> {

    @ExpectedScenarioState
    private GetAccountUseCase useCase;

    @ProvidedScenarioState
    private GetAccountQuery query;

    @ProvidedScenarioState
    private GetAccountOutput result;

    @ProvidedScenarioState
    private Exception thrownException;

    public GetAccountWhenStage retrieving_account_with_id_$(String accountId) {
        query = new GetAccountQuery(accountId);
        result = useCase.execute(query);
        return this;
    }

    public GetAccountWhenStage attempting_to_retrieve_account_with_id_$(String accountId) {
        query = new GetAccountQuery(accountId);
        try {
            result = useCase.execute(query);
        } catch (Exception e) {
            thrownException = e;
        }
        return this;
    }
}