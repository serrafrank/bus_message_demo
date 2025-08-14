package com.bus.demo.application.usecases.get_account;

import com.bus.demo.application.usecases.Query;

/**
 * Query object for the GetAccountUseCase.
 */
public record GetAccountQuery(
        String accountId
) implements Query {
}