package com.banking.mapper;

import com.banking.dto.AccountResponse;
import com.banking.dto.TransactionResponse;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction transaction, String accountNumber) {
        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .accountNumber(accountNumber)
                .transactionType(transaction.getTransactionType())
                .amount(transaction.getAmount())
                .balanceAfterTransaction(transaction.getBalanceAfterTransaction())
                .transactionDate(transaction.getTransactionDate())
                .description(transaction.getDescription())
                .build();
    }

    public AccountResponse toAccountResponse(Account account) {
        return AccountResponse.builder()
                .accountId(account.getAccountId())
                .accountNumber(account.getAccountNumber())
                .accountHolderName(account.getAccountHolderName())
                .balance(account.getBalance())
                .build();
    }
}
