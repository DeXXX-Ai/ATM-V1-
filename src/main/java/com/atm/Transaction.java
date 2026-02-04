package com.atm;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Transaction {
    // ORM: JPA entity for persisted transaction records.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private BigDecimal amount;
    private LocalDateTime date;
    private Long accountId;
    private Long userId;

    public Transaction() {}

    public Transaction(String type, BigDecimal amount, Long accountId) {
        this.type = type;
        this.amount = amount;
        this.accountId = accountId;
        this.date = LocalDateTime.now();
    }

    public Transaction(String type, BigDecimal amount, Long accountId, Long userId) {
        this.type = type;
        this.amount = amount;
        this.accountId = accountId;
        this.userId = userId;
        this.date = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getDate() { return date; }
    public Long getAccountId() { return accountId; }
    public Long getUserId() { return userId; }
}
