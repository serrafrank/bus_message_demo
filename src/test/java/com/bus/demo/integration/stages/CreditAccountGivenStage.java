package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.credit_account.CreditAccountUseCase;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;
import java.math.BigDecimal;

public class CreditAccountGivenStage extends Stage<CreditAccountGivenStage> {

    @ProvidedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ProvidedScenarioState
    private FakeMessageBus fakeMessageBus;

    @ProvidedScenarioState
    private CreditAccountUseCase useCase;

    @ProvidedScenarioState
    private BankAccount existingAccount;

    public CreditAccountGivenStage a_clean_infrastructure() {
        fakeRepository = new FakeBankAccountRepository();
        fakeMessageBus = new FakeMessageBus();
        return this;
    }

    public CreditAccountGivenStage a_credit_account_use_case() {
        useCase = new CreditAccountUseCase(fakeMessageBus, fakeRepository);
        return this;
    }

    public CreditAccountGivenStage an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(String accountId, String ownerName, BigDecimal balance, String currency) {
        BankAccountId id = new BankAccountId(accountId);
        Money money = Money.of(balance, currency);
        existingAccount = new BankAccount(id, ownerName, money);
        fakeRepository.preloadAccount(existingAccount);
        return this;
    }

    public CreditAccountGivenStage the_repository_will_throw_an_exception(String message) {
        fakeRepository.simulateException(message);
        return this;
    }

    public CreditAccountGivenStage the_message_bus_will_throw_an_exception(String message) {
        fakeMessageBus.simulateException(message);
        return this;
    }
}
