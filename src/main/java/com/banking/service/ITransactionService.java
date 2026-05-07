package com.banking.service;

import com.banking.dto.*;

public interface ITransactionService {

    /**
     * Deposits money into an account
     * 
     * @param depositRequest contains account number and amount
     * @return TransactionResponse with transaction details
     */
    TransactionResponse deposit(DepositRequest depositRequest);

    /**
     * Withdraws money from an account
     * 
     * @param withdrawRequest contains account number and amount
     * @return TransactionResponse with transaction details
     */
    TransactionResponse withdraw(WithdrawRequest withdrawRequest);

    /**
     * Retrieves account information
     * 
     * @param accountNumber the account number
     * @return AccountResponse with account details
     */
    AccountResponse getAccountInfo(String accountNumber);
}
