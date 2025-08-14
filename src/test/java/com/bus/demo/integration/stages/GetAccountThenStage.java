package com.bus.demo.integration.stages;

import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.application.usecases.get_account.GetAccountOutput;
import com.bus.demo.application.usecases.get_account.GetAccountQuery;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import java.math.BigDecimal;

public class GetAccountThenStage extends Stage<GetAccountThenStage> {

    @ExpectedScenarioState
    private GetAccountQuery query;

    @ExpectedScenarioState
    private GetAccountOutput result;

    @ExpectedScenarioState
    private Exception thrownException;

    @ExpectedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ExpectedScenarioState
    private FakeMessageBus fakeMessageBus;

    public GetAccountThenStage the_account_should_be_retrieved_successfully() {
        assertThat(result).isNotNull();
        assertThat(result.accountId()).isNotNull().isNotEmpty();
        assertThat(result.ownerName()).isNotNull().isNotEmpty();
        assertThat(result.balance()).isNotNull();
        assertThat(result.currency()).isNotNull().isNotEmpty();
        return this;
    }

    public GetAccountThenStage the_account_details_should_match_id_$_owner_$_balance_$_and_currency_$(String expectedId, String expectedOwner, BigDecimal expectedBalance, String expectedCurrency) {
        assertThat(result.accountId()).isEqualTo(expectedId);
        assertThat(result.ownerName()).isEqualTo(expectedOwner);
        assertThat(result.balance()).isEqualTo(expectedBalance);
        assertThat(result.currency()).isEqualTo(expectedCurrency);
        return this;
    }

    public GetAccountThenStage no_events_should_be_published() {
        assertThat(fakeMessageBus.wasAnyEventPublished()).isFalse();
        assertThat(fakeMessageBus.getPublishedEventCount()).isEqualTo(0);
        return this;
    }

    public GetAccountThenStage an_exception_should_be_thrown_with_message(String expectedMessage) {
        assertThat(thrownException).isNotNull();
        assertThat(thrownException.getMessage()).contains(expectedMessage);
        return this;
    }
}