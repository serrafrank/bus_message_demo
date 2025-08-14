package com.bus.demo.integration;

import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.integration.stages.DebitAccountGivenStage;
import com.bus.demo.integration.stages.DebitAccountThenStage;
import com.bus.demo.integration.stages.DebitAccountWhenStage;
import com.tngtech.jgiven.junit5.ScenarioTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("DebitAccountUseCase Integration Tests")
public class DebitAccountUseCaseIntegrationTest extends ScenarioTest<
        DebitAccountGivenStage,
        DebitAccountWhenStage,
        DebitAccountThenStage> {

    @Test
    @DisplayName("Should debit account successfully with valid data")
    void shouldDebitAccountSuccessfully() {
        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_debit_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "John Doe", new BigDecimal("100.00"), "EUR");

        when().debiting_account_$_with_amount_$_and_currency_$(accountId, new BigDecimal("30.00"), "EUR");

        then().the_account_should_be_debited_successfully()
                .and().the_new_balance_should_be_$_with_currency_$(new BigDecimal("70.00"), "EUR")
                .and().the_account_should_be_saved_in_repository()
                .and().an_account_debited_event_should_be_published();
    }

    @Test
    @DisplayName("Should handle insufficient funds")
    void shouldHandleInsufficientFunds() {

        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_debit_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "Jane Doe", new BigDecimal("50.00"), "USD");

        when().attempting_to_debit_account_$_with_amount_$_and_currency_$(accountId, new BigDecimal("100.00"), "USD");

        then().an_exception_should_be_thrown_with_message("Insufficient funds");
    }

    @Test
    @DisplayName("Should handle account not found")
    void shouldHandleAccountNotFound() {
        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_debit_account_use_case();

        when().attempting_to_debit_account_$_with_amount_$_and_currency_$(accountId, new BigDecimal("50.00"), "EUR");

        then().an_exception_should_be_thrown_with_message("Account not found");
    }

    @Test
    @DisplayName("Should handle repository failure during debit")
    void shouldHandleRepositoryFailure() {
        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_debit_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "Bob Smith", new BigDecimal("200.00"), "USD")
                .and().the_repository_will_throw_an_exception("Database connection failed");

        when().attempting_to_debit_account_$_with_amount_$_and_currency_$(accountId, new BigDecimal("25.00"), "USD");

        then().an_exception_should_be_thrown_with_message("Database connection failed");
    }

    @Test
    @DisplayName("Should handle message bus failure during debit")
    void shouldHandleMessageBusFailure() {

        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_debit_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "Alice Johnson", new BigDecimal("300.00"), "USD")
                .and().the_message_bus_will_throw_an_exception("Event publishing failed");

        when().attempting_to_debit_account_$_with_amount_$_and_currency_$(accountId, new BigDecimal("75.00"), "USD");

        then().an_exception_should_be_thrown_with_message("Event publishing failed");
    }
}
