package com.banking.enums;

public enum TransactionType {
    DEPOSIT("Deposit"),
    WITHDRAW("Withdrawal");

    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
