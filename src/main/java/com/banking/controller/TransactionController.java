package com.banking.controller;

import com.banking.dto.*;
import com.banking.service.ITransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transaction Management", description = "APIs for managing bank transactions")
public class TransactionController {

    private final ITransactionService transactionService;

    /**
     * Deposit money into an account
     * 
     * @param depositRequest DepositRequest containing account number and amount
     * @return TransactionResponse with transaction details
     */
    @PostMapping("/deposit")
    @Operation(summary = "Deposit money to account", description = "Deposit a specified amount into a bank account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Deposit successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Account not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody DepositRequest depositRequest) {
        log.info("Deposit request received for account: {}", depositRequest.getAccountNumber());
        TransactionResponse response = transactionService.deposit(depositRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Withdraw money from an account
     * 
     * @param withdrawRequest WithdrawRequest containing account number and amount
     * @return TransactionResponse with transaction details
     */
    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw money from account", description = "Withdraw a specified amount from a bank account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Withdrawal successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request or insufficient funds"),
            @ApiResponse(responseCode = "404", description = "Account not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody WithdrawRequest withdrawRequest) {
        log.info("Withdrawal request received for account: {}", withdrawRequest.getAccountNumber());
        TransactionResponse response = transactionService.withdraw(withdrawRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get account information
     * 
     * @param accountNumber the account number
     * @return AccountResponse with account details
     */
    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get account information", description = "Retrieve details and balance of a specific account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account information retrieved"),
            @ApiResponse(responseCode = "404", description = "Account not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AccountResponse> getAccountInfo(
            @PathVariable String accountNumber) {
        log.info("Account info request for: {}", accountNumber);
        AccountResponse response = transactionService.getAccountInfo(accountNumber);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
