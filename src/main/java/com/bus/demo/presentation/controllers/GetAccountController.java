package com.bus.demo.presentation.controllers;

import com.bus.demo.application.usecases.get_account.GetAccountQuery;
import com.bus.demo.application.usecases.get_account.GetAccountUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts/{accountId}")
@RequiredArgsConstructor
@Tag(name = "Account API", description = "API for retrieving bank account information")
public class GetAccountController {

    private final GetAccountUseCase getAccountUseCase;

    @Operation(summary = "Get account details", description = "Retrieves the details of a specific bank account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account details retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = GetAccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Account not found", content = @Content)
    })
    @GetMapping
    public ResponseEntity<GetAccountResponse> getAccount(
            @Parameter(description = "ID of the account to retrieve", required = true)
            @PathVariable final String accountId) {
        try {
            final GetAccountQuery useCaseQuery = new GetAccountQuery(accountId);
            final com.bus.demo.application.usecases.get_account.GetAccountOutput useCaseOutput = getAccountUseCase.execute(useCaseQuery);
            final GetAccountResponse getAccountResponse = new GetAccountResponse(
                    useCaseOutput.accountId(),
                    useCaseOutput.ownerName(),
                    useCaseOutput.balance(),
                    useCaseOutput.currency()
            );
            return ResponseEntity.ok(getAccountResponse);
        } catch (final Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * Response record embedded in the controller.
     */
    public record GetAccountResponse(
            @Schema(description = "Unique identifier of the account", example = "ACC_123e4567-e89b-12d3-a456-426614174000")
            String accountId,
            @Schema(description = "Name of the account owner", example = "John Doe")
            String ownerName,
            @Schema(description = "Current balance of the account", example = "1000.00")
            BigDecimal balance,
            @Schema(description = "Currency code of the account", example = "EUR")
            String currency
    ) {}
}
