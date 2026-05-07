package com.banking.service;

import com.banking.dto.*;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.enums.TransactionType;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InvalidAmountException;
import com.banking.mapper.TransactionMapper;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.validator.TransactionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionValidator validator;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Account testAccount;
    private DepositRequest depositRequest;
    private WithdrawRequest withdrawRequest;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .accountId(1L)
                .accountNumber("ACC001")
                .accountHolderName("John Doe")
                .balance(new BigDecimal("1000.00"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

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
    }

    @Test
    void testDepositSuccess() {
        // Given
        BigDecimal newBalance = new BigDecimal("1500.00");
        Transaction transaction = Transaction.builder()
                .transactionId(1L)
                .account(testAccount)
                .transactionType(TransactionType.DEPOSIT)
                .amount(depositRequest.getAmount())
                .balanceAfterTransaction(newBalance)
                .transactionDate(LocalDateTime.now())
                .description("Test Deposit")
                .build();

        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toResponse(any(), any())).thenReturn(TransactionResponse.builder()
                .transactionId(1L)
                .accountNumber("ACC001")
                .transactionType(TransactionType.DEPOSIT)
                .amount(depositRequest.getAmount())
                .balanceAfterTransaction(newBalance)
                .build());

        // When
        TransactionResponse response = transactionService.deposit(depositRequest);

        // Then
        assertNotNull(response);
        assertEquals(TransactionType.DEPOSIT, response.getTransactionType());
        assertEquals(depositRequest.getAmount(), response.getAmount());
        verify(accountRepository, times(1)).findByAccountNumber("ACC001");
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testWithdrawSuccess() {
        // Given
        BigDecimal newBalance = new BigDecimal("800.00");
        Transaction transaction = Transaction.builder()
                .transactionId(1L)
                .account(testAccount)
                .transactionType(TransactionType.WITHDRAW)
                .amount(withdrawRequest.getAmount())
                .balanceAfterTransaction(newBalance)
                .transactionDate(LocalDateTime.now())
                .description("Test Withdrawal")
                .build();

        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toResponse(any(), any())).thenReturn(TransactionResponse.builder()
                .transactionId(1L)
                .accountNumber("ACC001")
                .transactionType(TransactionType.WITHDRAW)
                .amount(withdrawRequest.getAmount())
                .balanceAfterTransaction(newBalance)
                .build());

        // When
        TransactionResponse response = transactionService.withdraw(withdrawRequest);

        // Then
        assertNotNull(response);
        assertEquals(TransactionType.WITHDRAW, response.getTransactionType());
        verify(accountRepository, times(1)).findByAccountNumber("ACC001");
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testDepositAccountNotFound() {
        // Given
        when(accountRepository.findByAccountNumber("INVALID")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AccountNotFoundException.class, () -> {
            transactionService.deposit(DepositRequest.builder()
                    .accountNumber("INVALID")
                    .amount(new BigDecimal("100.00"))
                    .build());
        });
    }

    @Test
    void testWithdrawInsufficientFunds() {
        // Given
        testAccount.setBalance(new BigDecimal("100.00"));
        withdrawRequest.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(testAccount));
        doThrow(new InvalidAmountException("Insufficient balance"))
                .when(validator).validateSufficientBalance(any(), any());

        // When & Then
        assertThrows(InvalidAmountException.class, () -> {
            transactionService.withdraw(withdrawRequest);
        });
    }
}
