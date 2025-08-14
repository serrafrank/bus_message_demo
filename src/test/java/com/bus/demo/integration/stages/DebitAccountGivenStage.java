package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.debit_account.DebitAccountUseCase;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;
import java.math.BigDecimal;

public class DebitAccountGivenStage extends Stage<DebitAccountGivenStage> {

    @ProvidedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ProvidedScenarioState
    private FakeMessageBus fakeMessageBus;

    @ProvidedScenarioState
    private DebitAccountUseCase useCase;

    @ProvidedScenarioState
    private BankAccount existingAccount;

    public DebitAccountGivenStage a_clean_infrastructure() {
        fakeRepository = new FakeBankAccountRepository();
        fakeMessageBus = new FakeMessageBus();
        return this;
    }

    public DebitAccountGivenStage a_debit_account_use_case() {
        useCase = new DebitAccountUseCase(fakeMessageBus, fakeRepository);
        return this;
    }

    public DebitAccountGivenStage an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(String accountId, String ownerName, BigDecimal balance, String currency) {
        BankAccountId id = new BankAccountId(accountId);
        Money money = Money.of(balance, currency);
        existingAccount = new BankAccount(id, ownerName, money);
        fakeRepository.preloadAccount(existingAccount);
        return this;
    }

    public DebitAccountGivenStage the_repository_will_throw_an_exception(String message) {
        fakeRepository.simulateException(message);
        return this;
    }

    public DebitAccountGivenStage the_message_bus_will_throw_an_exception(String message) {
        fakeMessageBus.simulateException(message);
        return this;
    }
}
