package com.bus.demo.integration;

import com.bus.demo.integration.stages.CreateAccountGivenStage;
import com.bus.demo.integration.stages.CreateAccountThenStage;
import com.bus.demo.integration.stages.CreateAccountWhenStage;
import com.tngtech.jgiven.junit5.ScenarioTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CreateAccountUseCase Integration Tests")
public class CreateAccountUseCaseIntegrationTest extends ScenarioTest<
        CreateAccountGivenStage,
        CreateAccountWhenStage,
        CreateAccountThenStage> {

    @Test
    @DisplayName("Should create account successfully with valid data")
    void shouldCreateAccountSuccessfully() {
        given().a_clean_infrastructure()
                .and().a_create_account_use_case();

        when().creating_an_account_with_owner_$_initial_balance_$_and_currency_$("John Doe", new BigDecimal("100.00"), "EUR");

        then().the_account_should_be_created_successfully()
                .and().the_account_should_be_saved_in_repository()
                .and().domain_events_should_be_published();
    }

    @Test
    @DisplayName("Should handle repository failure gracefully")
    void shouldHandleRepositoryFailure() {
        given().a_clean_infrastructure()
                .and().a_create_account_use_case()
                .and().the_repository_will_throw_an_exception("Database connection failed");

        when().attempting_to_create_an_account_with_owner_$_initial_balance_$_and_currency_$("Jane Doe", new BigDecimal("50.00"), "USD");

        then().an_exception_should_be_thrown_with_message("Database connection failed");
    }

    @Test
    @DisplayName("Should handle message bus failure gracefully")
    void shouldHandleMessageBusFailure() {
        given().a_clean_infrastructure()
                .and().a_create_account_use_case()
                .and().the_message_bus_will_throw_an_exception("Event publishing failed");

        when().attempting_to_create_an_account_with_owner_$_initial_balance_$_and_currency_$("Bob Smith", new BigDecimal("200.00"), "EUR");

        then().an_exception_should_be_thrown_with_message("Event publishing failed");
    }
}
