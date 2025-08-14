package com.bus.demo.domain.repositories;

import com.bus.demo.domain.entities.BankAccount;
import com.bus.demo.domain.valueobjects.BankAccountId;
import java.util.Optional;

public interface BankAccountRepository {

    void save(BankAccount account);

    Optional<BankAccount> findById(BankAccountId bankAccountId);

    boolean existsById(BankAccountId bankAccountId);
}