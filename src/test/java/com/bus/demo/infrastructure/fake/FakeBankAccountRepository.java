package com.bus.demo.infrastructure.fake;

import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.repositories.BankAccountRepository;
import com.bus.demo.domain.valueobjects.BankAccountId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FakeBankAccountRepository implements BankAccountRepository {

    private final Map<BankAccountId, BankAccount> accounts = new HashMap<>();

    private final List<BankAccount> savedAccounts = new ArrayList<>();

    private boolean shouldThrowException = false;

    private String exceptionMessage = "Repository error";

    public void deleteAll() {
        accounts.clear();
        savedAccounts.clear();
    }

    @Override
    public void save(BankAccount account) {
        if (shouldThrowException) {
            throw new RuntimeException(exceptionMessage);
        }
        accounts.put(account.aggregateId(), account);
        savedAccounts.add(account);
    }

    @Override
    public Optional<BankAccount> findById(BankAccountId bankAccountId) {
        if (shouldThrowException) {
            throw new RuntimeException(exceptionMessage);
        }
        return Optional.ofNullable(accounts.get(bankAccountId));
    }

    @Override
    public boolean existsById(BankAccountId bankAccountId) {
        if (shouldThrowException) {
            throw new RuntimeException(exceptionMessage);
        }
        return accounts.containsKey(bankAccountId);
    }

    // Test helper methods
    public void reset() {
        accounts.clear();
        savedAccounts.clear();
        shouldThrowException = false;
        exceptionMessage = "Repository error";
    }

    public void simulateException(String message) {
        this.shouldThrowException = true;
        this.exceptionMessage = message;
    }

    public void stopSimulatingException() {
        this.shouldThrowException = false;
    }

    public List<BankAccount> getSavedAccounts() {
        return new ArrayList<>(savedAccounts);
    }

    public int getSaveCallCount() {
        return savedAccounts.size();
    }

    public boolean wasAccountSaved(BankAccountId bankAccountId) {
        return savedAccounts.stream()
                .anyMatch(account -> account.aggregateId().equals(bankAccountId));
    }

    public void preloadAccount(BankAccount account) {
        accounts.put(account.aggregateId(), account);
    }
}