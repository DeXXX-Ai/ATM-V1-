package com.atm;

import java.math.BigDecimal;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "accounttype")
@Table(name = "accounts")
public class Account implements BankAccount {
    // ORM: JPA entity representing the accounts table.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountNumber;
    private String iban;
    private BigDecimal balance;
    private Long userId;

    public Account() {}

    public Account(String accountNumber, String iban, BigDecimal balance, Long userId) {
        this.accountNumber = accountNumber;
        this.iban = iban;
        this.balance = balance;
        this.userId = userId;
    }

    @Override
    public Long getId() { return id; }

    @Override
    public String getAccountNumber() { return accountNumber; }

    @Override
    public String getIban() { return iban; }

    @Override
    public BigDecimal getBalance() { return balance; }

    @Override
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    @Override
    public Long getUserId() { return userId; }

    @Override
    public String getAccountType() { return getClass().getSimpleName().toUpperCase(); }
}
