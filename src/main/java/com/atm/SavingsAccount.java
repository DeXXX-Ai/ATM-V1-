package com.atm;

import java.math.BigDecimal;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * SavingsAccount - Another concrete implementation of BankAccount
 * Demonstrates Liskov Substitution Principle - can substitute BankAccount
 * Could have different behavior (e.g., interest rates, withdrawal limits)
 */
@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends Account {
    // LSP/OCP: alternative account type without changing service code.

    public SavingsAccount() {}

    public SavingsAccount(String accountNumber, String iban, BigDecimal balance, Long userId) {
        super(accountNumber, iban, balance, userId);
    }
}
