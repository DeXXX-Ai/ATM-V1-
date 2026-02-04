package com.atm;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.EntityManager;

public class JpaBank implements Bank {
    private final DatabaseManager dbManager;
    private final BankDataSeeder seeder;

    public JpaBank() {
        // DIP: default wiring uses DatabaseManager but Bank stays an abstraction.
        this(DatabaseManager.getInstance());
    }

    public JpaBank(DatabaseManager dbManager) {
        // SRP: Bank owns persistence + transaction behavior for accounts.
        this.dbManager = dbManager;
        this.seeder = new BankDataSeeder(dbManager);
        this.seeder.seedDataOnce();
    }

    @Override
    public User login(String name, String pin) {
        // ORM: JPA query against AppUser entity.
        try (EntityManager em = dbManager.createEntityManager()) {
            List<AppUser> users = em.createQuery(
                            "SELECT u FROM AppUser u WHERE u.name = :name AND u.pin = :pin ORDER BY u.id DESC",
                            AppUser.class)
                    .setParameter("name", name)
                    .setParameter("pin", pin)
                    .setMaxResults(1)
                    .getResultList();
            return users.isEmpty() ? null : users.get(0);
        }
    }

    @Override
    public BankAccount getAccount(Long userId) {
        // ORM: JPA query against Account entity.
        try (EntityManager em = dbManager.createEntityManager()) {
            List<Account> accounts = em.createQuery(
                            "SELECT a FROM Account a WHERE a.userId = :uid ORDER BY a.id DESC",
                            Account.class)
                    .setParameter("uid", userId)
                    .setMaxResults(1)
                    .getResultList();
            return accounts.isEmpty() ? null : accounts.get(0);
        }
    }

    @Override
    public BankAccount deposit(Long accountId, BigDecimal amount) {
        // ORM + SRP: Bank performs account mutation and transaction persistence.
        try (EntityManager em = dbManager.createEntityManager()) {
            em.getTransaction().begin();
            Account acc = em.find(Account.class, accountId);
            if (acc == null) {
                em.getTransaction().rollback();
                return null;
            }
            acc.setBalance(acc.getBalance().add(amount));
            Transaction tx = new Transaction("DEPOSIT", amount, acc.getId(), acc.getUserId());
            em.persist(tx);
            em.getTransaction().commit();
            return acc;
        }
    }

    @Override
    public BankAccount withdraw(Long accountId, BigDecimal amount) {
        // ORM + SRP: Bank performs account mutation and transaction persistence.
        try (EntityManager em = dbManager.createEntityManager()) {
            em.getTransaction().begin();
            Account acc = em.find(Account.class, accountId);
            if (acc == null) {
                em.getTransaction().rollback();
                return null;
            }
            if (acc.getBalance().compareTo(amount) < 0) {
                em.getTransaction().rollback();
                return null;
            }
            acc.setBalance(acc.getBalance().subtract(amount));
            Transaction tx = new Transaction("WITHDRAW", amount, acc.getId(), acc.getUserId());
            em.persist(tx);
            em.getTransaction().commit();
            return acc;
        }
    }

    @Override
    public BankAccount transfer(Long fromAccountId, String toIban, BigDecimal amount) {
        // ORM + SRP: Bank performs account mutation and transaction persistence.
        String normalizedIban = normalizeIban(toIban);
        if (normalizedIban.isEmpty()) {
            return null;
        }
        try (EntityManager em = dbManager.createEntityManager()) {
            List<Account> toAccounts = em.createQuery(
                            "SELECT a FROM Account a WHERE a.iban = :iban ORDER BY a.id DESC",
                            Account.class)
                    .setParameter("iban", normalizedIban)
                    .setMaxResults(1)
                    .getResultList();

            if (toAccounts.isEmpty()) {
                return null;
            }

            Account toAcc = toAccounts.get(0);
            Account fromAcc = em.find(Account.class, fromAccountId);
            if (fromAcc == null) {
                return null;
            }

            if (fromAcc.getId().equals(toAcc.getId())) {
                return null;
            }

            if (fromAcc.getBalance().compareTo(amount) < 0) {
                return null;
            }

            em.getTransaction().begin();
            fromAcc.setBalance(fromAcc.getBalance().subtract(amount));
            toAcc.setBalance(toAcc.getBalance().add(amount));
            Transaction txOut = new Transaction("TRANSFER_OUT", amount, fromAcc.getId(), fromAcc.getUserId());
            Transaction txIn = new Transaction("TRANSFER_IN", amount, toAcc.getId(), toAcc.getUserId());
            em.persist(txOut);
            em.persist(txIn);
            em.getTransaction().commit();
            return fromAcc;
        }
    }

    @Override
    public List<Transaction> getTransactionHistory(Long userId, Long accountId) {
        // ORM: JPA query against Transaction entity.
        if (accountId == null || userId == null) {
            return java.util.Collections.emptyList();
        }
        try (EntityManager em = dbManager.createEntityManager()) {
            List<Transaction> transactions = em.createQuery(
                            "SELECT t FROM Transaction t WHERE t.userId = :userId OR t.accountId = :accountId ORDER BY t.date DESC",
                            Transaction.class)
                    .setParameter("userId", userId)
                    .setParameter("accountId", accountId)
                    .getResultList();
            return transactions;
        }
    }

    private String normalizeIban(String iban) {
        if (iban == null) {
            return "";
        }
        return iban.replaceAll("\\s+", "").toUpperCase();
    }
}
