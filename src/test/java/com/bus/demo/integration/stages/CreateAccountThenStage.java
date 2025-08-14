package com.bus.demo.integration.stages;

import static org.assertj.core.api.Assertions.assertThat;

import com.bus.demo.application.usecases.create_account.CreateAccountCommand;
import com.bus.demo.application.usecases.create_account.CreateAccountOutput;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ExpectedScenarioState;

public class CreateAccountThenStage extends Stage<CreateAccountThenStage> {

    @ExpectedScenarioState
    private CreateAccountCommand command;

    @ExpectedScenarioState
    private CreateAccountOutput result;

    @ExpectedScenarioState
    private Exception thrownException;

    @ExpectedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ExpectedScenarioState
    private FakeMessageBus fakeMessageBus;

    public CreateAccountThenStage the_account_should_be_created_successfully() {
        assertThat(result).isNotNull();
        assertThat(result.ownerName()).isEqualTo(command.ownerName());
        assertThat(result.balance()).isEqualTo(command.initialBalance());
        assertThat(result.currency()).isEqualTo(command.currency());
        assertThat(result.accountId()).isNotNull().isNotEmpty();
        return this;
    }

    public CreateAccountThenStage the_account_should_be_saved_in_repository() {
        assertThat(fakeRepository.getSaveCallCount()).isEqualTo(1);
        assertThat(fakeRepository.getSavedAccounts()).hasSize(1);
        return this;
    }

    public CreateAccountThenStage domain_events_should_be_published() {
        assertThat(fakeMessageBus.wasAnyEventPublished()).isTrue();
        assertThat(fakeMessageBus.getPublishedEventCount()).isGreaterThan(0);
        return this;
    }

    public CreateAccountThenStage an_exception_should_be_thrown_with_message(String expectedMessage) {
        assertThat(thrownException).isNotNull();
        assertThat(thrownException.getMessage()).contains(expectedMessage);
        return this;
    }
}