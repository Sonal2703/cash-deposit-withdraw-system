package com.banking.validator;

import com.banking.exception.InvalidAmountException;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class TransactionValidator {

    private static final BigDecimal MIN_AMOUNT = BigDecimal.ZERO;

    public void validateDepositAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(MIN_AMOUNT) <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero");
        }
    }

    public void validateWithdrawAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(MIN_AMOUNT) <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero");
        }
    }

    public void validateSufficientBalance(BigDecimal currentBalance, BigDecimal withdrawalAmount) {
        if (currentBalance.compareTo(withdrawalAmount) < 0) {
            throw new InvalidAmountException(
                    "Insufficient balance. Current balance: " + currentBalance +
                    ", Requested amount: " + withdrawalAmount
            );
        }
    }

    public void validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new InvalidAmountException("Account number cannot be empty");
        }
    }
}
