package com.bus.demo.integration.stages;

import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.application.usecases.debit_account.DebitAccountCommand;
import com.bus.demo.application.usecases.debit_account.DebitAccountOutput;
import com.bus.demo.domain.events.AccountDebitedEvent;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;
import java.math.BigDecimal;

public class DebitAccountThenStage extends Stage<DebitAccountThenStage> {

    @ExpectedScenarioState
    private DebitAccountCommand command;

    @ExpectedScenarioState
    private DebitAccountOutput result;

    @ExpectedScenarioState
    private Exception thrownException;

    @ExpectedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ExpectedScenarioState
    private FakeMessageBus fakeMessageBus;

    public DebitAccountThenStage the_account_should_be_debited_successfully() {
        assertThat(result).isNotNull();
        assertThat(result.newBalance()).isNotNull();
        return this;
    }

    public DebitAccountThenStage the_new_balance_should_be_$_with_currency_$(BigDecimal expectedBalance, String expectedCurrency) {
        assertThat(result.newBalance().getNumberStripped()).isEqualTo(expectedBalance);
        assertThat(result.newBalance().currency()).isEqualTo(expectedCurrency);
        return this;
    }

    public DebitAccountThenStage the_account_should_be_saved_in_repository() {
        assertThat(fakeRepository.getSaveCallCount()).isGreaterThan(0);
        return this;
    }

    public DebitAccountThenStage an_account_debited_event_should_be_published() {
        assertThat(fakeMessageBus.wasEventPublished(AccountDebitedEvent.class)).isTrue();
        assertThat(fakeMessageBus.getPublishedEventsOfType(AccountDebitedEvent.class)).hasSize(1);
        return this;
    }

    public DebitAccountThenStage an_exception_should_be_thrown_with_message(String expectedMessage) {
        assertThat(thrownException).isNotNull();
        assertThat(thrownException.getMessage()).contains(expectedMessage);
        return this;
    }
}