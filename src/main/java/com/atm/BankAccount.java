package com.atm;

import java.math.BigDecimal;

/**
 * BankAccount interface - demonstrates Liskov Substitution Principle
 * Any class implementing this interface can be substituted for BankAccount
 */
public interface BankAccount {
    // ISP/LSP: small contract implemented by multiple account types.
    Long getId();
    String getAccountNumber();
    String getIban();
    BigDecimal getBalance();
    void setBalance(BigDecimal balance);
    Long getUserId();
    String getAccountType();
}
