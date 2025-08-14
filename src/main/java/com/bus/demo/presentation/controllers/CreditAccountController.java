package com.bus.demo.presentation.controllers;

import com.bus.demo.application.usecases.credit_account.CreditAccountCommand;
import com.bus.demo.application.usecases.credit_account.CreditAccountOutput;
import com.bus.demo.application.usecases.credit_account.CreditAccountUseCase;
import com.bus.demo.presentation.dto.MoneyDTO;
import com.bus.demo.presentation.mappers.MoneyMapper;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts/credit")
@RequiredArgsConstructor
@Tag(name = "Account API", description = "API for managing bank accounts")
public class CreditAccountController {

    private final CreditAccountUseCase creditAccountUseCase;

    @Operation(summary = "Credit an account", description = "Deposits money into the specified account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account credited successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CreditAccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Error crediting account", content = @Content)
    })
    @PostMapping
    public ResponseEntity<CreditAccountResponse> creditAccount(
            @Parameter(description = "Transaction details", required = true)
            @RequestBody final CreditAccountRequest creditAccountRequest) {
        try {
            final MoneyDTO amountDTO = new MoneyDTO(creditAccountRequest.amount(), creditAccountRequest.currency());
            final CreditAccountCommand useCaseCommand = new CreditAccountCommand(creditAccountRequest.accountId(), MoneyMapper.toDomain(amountDTO));
            final CreditAccountOutput useCaseOutput = creditAccountUseCase.execute(useCaseCommand);

            final CreditAccountResponse creditAccountResponse = new CreditAccountResponse(
                    "Account credited successfully",
                    useCaseOutput.newBalance().getNumberStripped(),
                    useCaseOutput.newBalance().currency()
            );

            return ResponseEntity.ok(creditAccountResponse);
        } catch (final Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * Request record embedded in the controller.
     */
    public record CreditAccountRequest(
            @Schema(description = "ID of the account to credit", example = "ACC_123e4567-e89b-12d3-a456-426614174000", requiredMode = Schema.RequiredMode.REQUIRED)
            String accountId,
            @Schema(description = "Amount to credit to the account", example = "500.00", requiredMode = Schema.RequiredMode.REQUIRED)
            BigDecimal amount,
            @Schema(description = "Currency code for the transaction", example = "EUR", requiredMode = Schema.RequiredMode.REQUIRED)
            String currency
    ) {}

    /**
     * Response record embedded in the controller.
     */
    public record CreditAccountResponse(
            @Schema(description = "Success message for the credit operation", example = "Account credited successfully")
            String message,
            @Schema(description = "New balance after the credit operation", example = "1500.00")
            BigDecimal newBalance,
            @Schema(description = "Currency code of the account", example = "EUR")
            String currency
    ) {}
}
