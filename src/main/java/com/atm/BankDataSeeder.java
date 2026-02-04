package com.atm;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.EntityManager;

public class BankDataSeeder {
    private static boolean dataSeeded = false;
    private final DatabaseManager dbManager;

    public BankDataSeeder(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public void seedDataOnce() {
        // SRP/ORM: seed baseline entities through JPA once per JVM.
        if (dataSeeded) {
            return;
        }

        try (EntityManager em = dbManager.createEntityManager()) {
            em.getTransaction().begin();
            cleanupDuplicateUsers(em);
            cleanupDuplicateAccounts(em);
            em.getTransaction().commit();

            em.getTransaction().begin();

            AppUser anas = findUserByName(em, "Anas");
            if (anas == null) {
                anas = new AppUser("Anas", "NORMAL", "1234");
                em.persist(anas);
            }

            AppUser mani = findUserByName(em, "Mani");
            if (mani == null) {
                mani = new AppUser("Mani", "NORMAL", "5678");
                em.persist(mani);
            }

            AppUser technician = findUserByName(em, "Technician");
            if (technician == null) {
                technician = new AppUser("Technician", "TECH", "9999");
                em.persist(technician);
            }

            em.flush();

            ensureAccountForUser(em, anas, "ACC001", "DE89370400440532013000", new BigDecimal("5000"));
            ensureAccountForUser(em, mani, "ACC002", "FR1420041010050500013M02606", new BigDecimal("3000"));

            em.getTransaction().commit();
        }

        dataSeeded = true;
    }

    private AppUser findUserByName(EntityManager em, String name) {
        List<AppUser> users = em.createQuery(
                        "SELECT u FROM AppUser u WHERE u.name = :name ORDER BY u.id DESC",
                        AppUser.class)
                .setParameter("name", name)
                .setMaxResults(1)
                .getResultList();
        return users.isEmpty() ? null : users.get(0);
    }

    private void ensureAccountForUser(EntityManager em, AppUser user, String accountNumber, String iban, BigDecimal balance) {
        List<Account> accounts = em.createQuery(
                        "SELECT a FROM Account a WHERE a.userId = :uid ORDER BY a.id DESC",
                        Account.class)
                .setParameter("uid", user.getId())
                .setMaxResults(1)
                .getResultList();
        if (accounts.isEmpty()) {
            NormalAccount account = new NormalAccount(accountNumber, iban, balance, user.getId());
            em.persist(account);
        }
    }

    private void cleanupDuplicateUsers(EntityManager em) {
        List<String> duplicateNames = em.createQuery(
                        "SELECT u.name FROM AppUser u GROUP BY u.name HAVING COUNT(u) > 1",
                        String.class)
                .getResultList();

        for (String name : duplicateNames) {
            List<AppUser> users = em.createQuery(
                            "SELECT u FROM AppUser u WHERE u.name = :name ORDER BY u.id DESC",
                            AppUser.class)
                    .setParameter("name", name)
                    .getResultList();

            for (int i = 1; i < users.size(); i++) {
                em.remove(users.get(i));
            }
        }
    }

    private void cleanupDuplicateAccounts(EntityManager em) {
        List<String> duplicateIbans = em.createQuery(
                        "SELECT a.iban FROM Account a GROUP BY a.iban HAVING COUNT(a) > 1",
                        String.class)
                .getResultList();

        for (String iban : duplicateIbans) {
            List<Account> accounts = em.createQuery(
                            "SELECT a FROM Account a WHERE a.iban = :iban ORDER BY a.id DESC",
                            Account.class)
                    .setParameter("iban", iban)
                    .getResultList();

            for (int i = 1; i < accounts.size(); i++) {
                em.remove(accounts.get(i));
            }
        }
    }
}
