package com.atm;

import java.math.BigDecimal;
import java.util.List;

public interface Bank {
    // ISP: small interface focused on bank operations only.
    User login(String name, String pin);
    BankAccount getAccount(Long userId);
    BankAccount deposit(Long accountId, BigDecimal amount);
    BankAccount withdraw(Long accountId, BigDecimal amount);
    BankAccount transfer(Long fromAccountId, String toIban, BigDecimal amount);
    List<Transaction> getTransactionHistory(Long userId, Long accountId);
}
