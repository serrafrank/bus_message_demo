package com.bus.demo.integration;

import com.bus.demo.domain.valueobjects.BankAccountId;
import com.bus.demo.integration.stages.GetAccountGivenStage;
import com.bus.demo.integration.stages.GetAccountThenStage;
import com.bus.demo.integration.stages.GetAccountWhenStage;
import com.tngtech.jgiven.junit5.ScenarioTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GetAccountUseCase Integration Tests")
public class GetAccountUseCaseIntegrationTest extends ScenarioTest<
        GetAccountGivenStage,
        GetAccountWhenStage,
        GetAccountThenStage> {

    @Test
    @DisplayName("Should retrieve account successfully when account exists")
    void shouldRetrieveAccountSuccessfully() {
        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_get_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "John Doe", new BigDecimal("100.00"), "EUR");

        when().retrieving_account_with_id_$(accountId);

        then().the_account_should_be_retrieved_successfully()
                .and().the_account_details_should_match_id_$_owner_$_balance_$_and_currency_$(accountId, "John Doe", new BigDecimal("100.00"), "EUR")
                .and().no_events_should_be_published();
    }

    @Test
    @DisplayName("Should handle account not found")
    void shouldHandleAccountNotFound() {
        final String accountId = BankAccountId.generate().toString();

        given().a_clean_infrastructure()
                .and().a_get_account_use_case();

        when().attempting_to_retrieve_account_with_id_$(accountId);

        then().an_exception_should_be_thrown_with_message("Account not found");
    }

    @Test
    @DisplayName("Should handle repository failure during retrieval")
    void shouldHandleRepositoryFailure() {
        final String accountId = BankAccountId.generate().toString();
        given().a_clean_infrastructure()
                .and().a_get_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "Jane Doe", new BigDecimal("200.00"), "USD")
                .and().the_repository_will_throw_an_exception("Database connection failed");

        when().attempting_to_retrieve_account_with_id_$(accountId);

        then().an_exception_should_be_thrown_with_message("Database connection failed");
    }

    @Test
    @DisplayName("Should retrieve account with different currencies")
    void shouldRetrieveAccountWithDifferentCurrencies() {
        final String accountId = BankAccountId.generate().toString();

        given().a_clean_infrastructure()
                .and().a_get_account_use_case()
                .and().an_existing_account_with_id_$_owner_$_balance_$_and_currency_$(accountId, "Bob Smith", new BigDecimal("501"), "JPY");

        when().retrieving_account_with_id_$(accountId);

        then().the_account_should_be_retrieved_successfully()
                .and().the_account_details_should_match_id_$_owner_$_balance_$_and_currency_$(accountId, "Bob Smith", new BigDecimal("501"), "JPY");
    }
}
