package com.bus.demo.infrastructure.config;

import com.bus.demo.application.handlers.AccountCreditedEventHandler;
import com.bus.demo.application.handlers.AccountDebitedEventHandler;
import com.bus.demo.application.messaging.MessageBus;
import com.bus.demo.application.usecases.create_account.CreateAccountUseCase;
import com.bus.demo.application.usecases.credit_account.CreditAccountUseCase;
import com.bus.demo.application.usecases.debit_account.DebitAccountUseCase;
import com.bus.demo.application.usecases.get_account.GetAccountUseCase;
import com.bus.demo.domain.repositories.BankAccountRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationLayerConfiguration {

    // Event Handler Beans
    @Bean
    public AccountCreditedEventHandler accountCreditedEventHandler() {
        return new AccountCreditedEventHandler();
    }

    @Bean
    public AccountDebitedEventHandler accountDebitedEventHandler() {
        return new AccountDebitedEventHandler();
    }

    // Use Case Beans
    @Bean
    public CreateAccountUseCase createAccountUseCase(MessageBus messageBus, BankAccountRepository bankAccountRepository) {
        return new CreateAccountUseCase(messageBus, bankAccountRepository);
    }

    @Bean
    public CreditAccountUseCase creditAccountUseCase(MessageBus messageBus, BankAccountRepository bankAccountRepository) {
        return new CreditAccountUseCase(messageBus, bankAccountRepository);
    }

    @Bean
    public DebitAccountUseCase debitAccountUseCase(MessageBus messageBus, BankAccountRepository bankAccountRepository) {
        return new DebitAccountUseCase(messageBus, bankAccountRepository);
    }

    @Bean
    public GetAccountUseCase getAccountUseCase(MessageBus messageBus, BankAccountRepository bankAccountRepository) {
        return new GetAccountUseCase(messageBus, bankAccountRepository);
    }
}