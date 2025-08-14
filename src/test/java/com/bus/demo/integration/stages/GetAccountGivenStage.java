package com.bus.demo.integration.stages;

import com.bus.demo.application.usecases.get_account.GetAccountUseCase;
import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.domain.valueobjects.Money;
import com.bus.demo.infrastructure.fake.FakeBankAccountRepository;
import com.bus.demo.infrastructure.fake.FakeMessageBus;
import com.tngtech.jgiven.Stage;
import com.tngtech.jgiven.annotation.ProvidedScenarioState;
import java.math.BigDecimal;

public class GetAccountGivenStage extends Stage<GetAccountGivenStage> {

    @ProvidedScenarioState
    private FakeBankAccountRepository fakeRepository;

    @ProvidedScenarioState
    private FakeMessageBus fakeMessageBus;

    @ProvidedScenarioState
    private GetAccountUseCase useCase;

    @ProvidedScenarioState
    private BankAccount existingAccount;

    public GetAccountGivenStage a_clean_infrastructure() {
        fakeRepository = new FakeBankAccountRepository();
        fakeMessageBus = new FakeMessageBus();
        return this;
    }

    public GetAccountGivenStage a_get_account_use_case() {
        useCase = new GetAccountUseCase(fakeMessageBus, fakeRepository);
        return this;
    }

    public GetAccountGivenStage an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(String accountId, String ownerName, BigDecimal balance, String currency) {
        BankAccountId id = BankAccountId.of(accountId);
        Money initialMoney = Money.of(balance, currency);
        existingAccount = new BankAccount(id, ownerName, initialMoney);
        fakeRepository.preloadAccount(existingAccount);
        return this;
    }

    public GetAccountGivenStage the_repository_will_throw_an_exception(String message) {
        fakeRepository.simulateException(message);
        return this;
    }
}