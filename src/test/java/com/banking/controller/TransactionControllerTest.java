package com.banking.controller;

import com.banking.dto.*;
import com.banking.enums.TransactionType;
import com.banking.service.ITransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ITransactionService transactionService;

    private DepositRequest depositRequest;
    private WithdrawRequest withdrawRequest;
    private TransactionResponse transactionResponse;
    private AccountResponse accountResponse;

    @BeforeEach
    void setUp() {
        depositRequest = DepositRequest.builder()
                .accountNumber("ACC001")
                .amount(new BigDecimal("500.00"))
                .description("Test Deposit")
                .build();

        withdrawRequest = WithdrawRequest.builder()
                .accountNumber("ACC001")
                .amount(new BigDecimal("200.00"))
                .description("Test Withdrawal")
                .build();

        transactionResponse = TransactionResponse.builder()
                .transactionId(1L)
                .accountNumber("ACC001")
                .transactionType(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500.00"))
                .balanceAfterTransaction(new BigDecimal("1500.00"))
                .transactionDate(LocalDateTime.now())
                .description("Test Deposit")
                .build();

        accountResponse = AccountResponse.builder()
                .accountId(1L)
                .accountNumber("ACC001")
                .accountHolderName("John Doe")
                .balance(new BigDecimal("1000.00"))
                .build();
    }

    @Test
    void testDepositEndpoint() throws Exception {
        // Given
        when(transactionService.deposit(any(DepositRequest.class))).thenReturn(transactionResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/transactions/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value(1L))
                .andExpect(jsonPath("$.accountNumber").value("ACC001"))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"));
    }

    @Test
    void testWithdrawEndpoint() throws Exception {
        // Given
        transactionResponse.setTransactionType(TransactionType.WITHDRAW);
        transactionResponse.setAmount(new BigDecimal("200.00"));
        when(transactionService.withdraw(any(WithdrawRequest.class))).thenReturn(transactionResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/transactions/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(withdrawRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAW"));
    }

    @Test
    void testGetAccountInfoEndpoint() throws Exception {
        // Given
        when(transactionService.getAccountInfo("ACC001")).thenReturn(accountResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/transactions/account/ACC001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC001"))
                .andExpect(jsonPath("$.accountHolderName").value("John Doe"));
    }

    @Test
    void testDepositWithInvalidAmount() throws Exception {
        // Given
        DepositRequest invalidRequest = DepositRequest.builder()
                .accountNumber("ACC001")
                .amount(new BigDecimal("-100.00"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/transactions/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
