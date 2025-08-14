package com.bus.demo.presentation.controllers;

import com.bus.demo.application.usecases.debit_account.DebitAccountCommand;
import com.bus.demo.application.usecases.debit_account.DebitAccountOutput;
import com.bus.demo.application.usecases.debit_account.DebitAccountUseCase;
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
@RequestMapping("/api/accounts/debit")
@RequiredArgsConstructor
@Tag(name = "Account API", description = "API for managing bank accounts")
public class DebitAccountController {

    private final DebitAccountUseCase debitAccountUseCase;

    @Operation(summary = "Debit an account", description = "Withdraws money from the specified account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account debited successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = DebitAccountResponse.class))),
            @ApiResponse(responseCode = "400", description = "Error debiting account", content = @Content)
    })
    @PostMapping
    public ResponseEntity<DebitAccountResponse> debitAccount(
            @Parameter(description = "Transaction details", required = true)
            @RequestBody final DebitAccountRequest request) {
        try {
            final MoneyDTO amountDTO = new MoneyDTO(request.amount(), request.currency());
            final DebitAccountCommand useCaseCommand = new DebitAccountCommand(request.accountId(), MoneyMapper.toDomain(amountDTO));
            final DebitAccountOutput useCaseOutput = debitAccountUseCase.execute(useCaseCommand);

            final DebitAccountResponse debitAccountResponse = new DebitAccountResponse(
                    "Account debited successfully",
                    useCaseOutput.newBalance().getNumberStripped(),
                    useCaseOutput.newBalance().currency()
            );

            return ResponseEntity.ok(debitAccountResponse);
        } catch (final Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    /**
     * Request record embedded in the controller.
     */
    public record DebitAccountRequest(
            @Schema(description = "ID of the account to debit", example = "ACC_123e4567-e89b-12d3-a456-426614174000", requiredMode = Schema.RequiredMode.REQUIRED)
            String accountId,
            @Schema(description = "Amount to debit from the account", example = "200.00", requiredMode = Schema.RequiredMode.REQUIRED)
            BigDecimal amount,
            @Schema(description = "Currency code for the transaction", example = "EUR", requiredMode = Schema.RequiredMode.REQUIRED)
            String currency
    ) {}

    /**
     * Response record embedded in the controller.
     */
    public record DebitAccountResponse(
            @Schema(description = "Success message for the debit operation", example = "Account debited successfully")
            String message,
            @Schema(description = "New balance after the debit operation", example = "800.00")
            BigDecimal newBalance,
            @Schema(description = "Currency code of the account", example = "EUR")
            String currency
    ) {}
}
