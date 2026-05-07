package com.banking.service;

import com.banking.dto.*;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.enums.TransactionType;
import com.banking.exception.AccountNotFoundException;
import com.banking.mapper.TransactionMapper;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.validator.TransactionValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionServiceImpl implements ITransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionValidator validator;
    private final TransactionMapper transactionMapper;

    @Override
    public TransactionResponse deposit(DepositRequest depositRequest) {
        log.info("Processing deposit for account: {}", depositRequest.getAccountNumber());

        // Validate input
        validator.validateAccountNumber(depositRequest.getAccountNumber());
        validator.validateDepositAmount(depositRequest.getAmount());

        // Fetch account
        Account account = accountRepository.findByAccountNumber(depositRequest.getAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with number: " + depositRequest.getAccountNumber()
                ));

        // Update balance
        BigDecimal newBalance = account.getBalance().add(depositRequest.getAmount());
        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .account(updatedAccount)
                .transactionType(TransactionType.DEPOSIT)
                .amount(depositRequest.getAmount())
                .balanceAfterTransaction(newBalance)
                .description(depositRequest.getDescription())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Deposit successful. Transaction ID: {}, New Balance: {}",
                savedTransaction.getTransactionId(), newBalance);

        return transactionMapper.toResponse(savedTransaction, updatedAccount.getAccountNumber());
    }

    @Override
    public TransactionResponse withdraw(WithdrawRequest withdrawRequest) {
        log.info("Processing withdrawal for account: {}", withdrawRequest.getAccountNumber());

        // Validate input
        validator.validateAccountNumber(withdrawRequest.getAccountNumber());
        validator.validateWithdrawAmount(withdrawRequest.getAmount());

        // Fetch account
        Account account = accountRepository.findByAccountNumber(withdrawRequest.getAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with number: " + withdrawRequest.getAccountNumber()
                ));

        // Validate sufficient balance
        validator.validateSufficientBalance(account.getBalance(), withdrawRequest.getAmount());

        // Update balance
        BigDecimal newBalance = account.getBalance().subtract(withdrawRequest.getAmount());
        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .account(updatedAccount)
                .transactionType(TransactionType.WITHDRAW)
                .amount(withdrawRequest.getAmount())
                .balanceAfterTransaction(newBalance)
                .description(withdrawRequest.getDescription())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Withdrawal successful. Transaction ID: {}, New Balance: {}",
                savedTransaction.getTransactionId(), newBalance);

        return transactionMapper.toResponse(savedTransaction, updatedAccount.getAccountNumber());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountInfo(String accountNumber) {
        log.info("Fetching account info for: {}", accountNumber);

        validator.validateAccountNumber(accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with number: " + accountNumber
                ));

        return transactionMapper.toAccountResponse(account);
    }
}
