package com.bus.demo.integration.stages;

import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.application.usecases.credit_account.CreditAccountCommand;
import com.bus.demo.application.usecases.credit_account.CreditAccountOutput;
import com.bus.demo.domain.events.AccountCreditedEvent;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import java.math.BigDecimal;

public class CreditAccountThenStage extends Stage<CreditAccountThenStage> {

    @ExpectedScenarioState
    private CreditAccountCommand command;

    @ExpectedScenarioState
    private CreditAccountOutput result;

    @ExpectedScenarioState
    private Exception thrownException;

    @ExpectedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ExpectedScenarioState
    private FakeMessageBus fakeMessageBus;

    public CreditAccountThenStage the_account_should_be_credited_successfully() {
        assertThat(result).isNotNull();
        assertThat(result.newBalance()).isNotNull();
        return this;
    }

    public CreditAccountThenStage the_new_balance_should_be_$_with_currency_$(BigDecimal expectedBalance, String expectedCurrency) {
        assertThat(result.newBalance().getNumberStripped()).isEqualTo(expectedBalance);
        assertThat(result.newBalance().currency()).isEqualTo(expectedCurrency);
        return this;
    }

    public CreditAccountThenStage the_account_should_be_saved_in_repository() {
        assertThat(fakeRepository.getSaveCallCount()).isGreaterThan(0);
        return this;
    }

    public CreditAccountThenStage an_account_credited_event_should_be_published() {
        assertThat(fakeMessageBus.wasEventPublished(AccountCreditedEvent.class)).isTrue();
        assertThat(fakeMessageBus.getPublishedEventsOfType(AccountCreditedEvent.class)).hasSize(1);
        return this;
    }

    public CreditAccountThenStage an_exception_should_be_thrown_with_message(String expectedMessage) {
        assertThat(thrownException).isNotNull();
        assertThat(thrownException.getMessage()).contains(expectedMessage);
        return this;
    }
}
