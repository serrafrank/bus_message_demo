package com.bus.demo.infrastructure.repositories;

import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.repositories.BankAccountRepository;
import com.bus.demo.domain.valueobjects.BankAccountId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryBankAccountRepository implements BankAccountRepository {

    private final List<BankAccount> accounts = new ArrayList<>();

    @Override
    public void save(final BankAccount account) {
        // Remove existing account with same ID if present
        accounts.removeIf(existing -> existing.aggregateId().equals(account.aggregateId()));
        accounts.add(account);
    }

    @Override
    public Optional<BankAccount> findById(final BankAccountId bankAccountId) {
        return accounts.stream()
                .filter(account -> account.aggregateId().equals(bankAccountId))
                .findFirst();
    }

    @Override
    public boolean existsById(final BankAccountId bankAccountId) {
        return accounts.stream()
                .anyMatch(account -> account.aggregateId().equals(bankAccountId));
    }
}
