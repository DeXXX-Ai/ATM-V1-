package com.atm;

import java.math.BigDecimal;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * NormalAccount - Concrete implementation of BankAccount
 * Demonstrates Liskov Substitution Principle - can substitute BankAccount
 */
@Entity
@DiscriminatorValue("NORMAL")
public class NormalAccount extends Account {
    // LSP/OCP: can be substituted wherever BankAccount is used.

    public NormalAccount() {}

    public NormalAccount(String accountNumber, String iban, BigDecimal balance, Long userId) {
        super(accountNumber, iban, balance, userId);
    }
}
