package com.bus.demo.presentation.controllers;

import com.bus.demo.application.usecases.create_account.CreateAccountCommand;
import com.bus.demo.application.usecases.create_account.CreateAccountOutput;
import com.bus.demo.application.usecases.create_account.CreateAccountUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Account API", description = "API for managing bank accounts")
public class CreateAccountController {

    private final CreateAccountUseCase createAccountUseCase;

    /**
     * Request record embedded in the controller.
     */
    public record CreateAccountRequest(
            @Schema(description = "Name of the account owner", example = "John Doe", requiredMode = RequiredMode.REQUIRED)
            String ownerName,
            @Schema(description = "Initial balance for the account", example = "1000.00", requiredMode = RequiredMode.REQUIRED)
            BigDecimal initialBalance,
            @Schema(description = "Currency code for the account", example = "EUR", requiredMode = RequiredMode.REQUIRED)
            String currency
    ) {}

    /**
     * Response record embedded in the controller.
     */
    public record CreateAccountResponse(
            @Schema(description = "Unique identifier of the created account", example = "ACC_123e4567-e89b-12d3-a456-426614174000")
            String accountId,
            @Schema(description = "Name of the account owner", example = "John Doe")
            String ownerName,
            @Schema(description = "Current balance of the account", example = "1000.00")
            BigDecimal balance,
            @Schema(description = "Currency code of the account", example = "EUR")
            String currency
    ) {}

    @Operation(summary = "Create a new bank account", description = "Creates a new bank account with the specified owner name and initial balance")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account created successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CreateAccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data", content = @Content)
    })
    @PostMapping
    public ResponseEntity<CreateAccountResponse> createAccount(
            @Parameter(description = "Account creation details", required = true)
            @RequestBody final CreateAccountRequest request) {
        try {
            final CreateAccountCommand useCaseCommand = new CreateAccountCommand(request.ownerName(), request.initialBalance(), request.currency());
            final CreateAccountOutput useCaseOutput = createAccountUseCase.execute(useCaseCommand);
            final CreateAccountResponse createAccountResponse = new CreateAccountResponse(
                    useCaseOutput.accountId(),
                    useCaseOutput.ownerName(),
                    useCaseOutput.balance(),
                    useCaseOutput.currency()
            );
            return ResponseEntity.ok(createAccountResponse);
        } catch (final Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
