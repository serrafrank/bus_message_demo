package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.create_account.CreateAccountUseCase;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;

public class CreateAccountGivenStage extends Stage<CreateAccountGivenStage> {

    @ProvidedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ProvidedScenarioState
    private FakeMessageBus fakeMessageBus;

    @ProvidedScenarioState
    private CreateAccountUseCase useCase;

    public CreateAccountGivenStage a_clean_infrastructure() {
        fakeRepository = new FakeBankAccountRepository();
        fakeMessageBus = new FakeMessageBus();
        return this;
    }

    public CreateAccountGivenStage a_create_account_use_case() {
        useCase = new CreateAccountUseCase(fakeMessageBus, fakeRepository);
        return this;
    }

    public CreateAccountGivenStage the_repository_will_throw_an_exception(String message) {
        fakeRepository.simulateException(message);
        return this;
    }

    public CreateAccountGivenStage the_message_bus_will_throw_an_exception(String message) {
        fakeMessageBus.simulateException(message);
        return this;
    }
}