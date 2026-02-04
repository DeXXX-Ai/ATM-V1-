package com.atm;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ATMService {
    private static final String SOFTWARE_VERSION = "ATM-Software v1.0.0";
    // DIP: ATMService depends on abstractions, not concrete implementations.
    private final Bank bank;
    private final CashStore cashInventory;
    private final ReceiptService receiptPrinter;

    public ATMService() {
        // SRP/DIP: compose default collaborators here, keep ATM logic separate from persistence/hardware.
        this(new JpaBank(DatabaseManager.getInstance()), new CashInventory(), new ReceiptPrinter());
    }

    public ATMService(Bank bank, CashStore cashInventory, ReceiptService receiptPrinter) {
        // DIP: accepts interfaces so any implementation can be injected.
        this.bank = bank;
        this.cashInventory = cashInventory;
        this.receiptPrinter = receiptPrinter;
    }

    // LSP: Method returns concrete type but can be used polymorphically via User interface
    public User login(String name, String pin) {
        // SRP: authentication delegated to Bank actor.
        return bank.login(name, pin);
    }

    // LSP: Method returns interface type - can accept any BankAccount implementation
    public BankAccount getAccount(Long userId) {
        // SRP: account retrieval delegated to Bank actor.
        return bank.getAccount(userId);
    }

    // LSP: Accepts BankAccount interface - can work with any implementation
    public void checkBalance(BankAccount account) {
        // LSP: works with any BankAccount implementation.
        System.out.println("\nAccount: " + account.getAccountNumber());
        System.out.println("Balance: $" + account.getBalance());
    }

    // LSP: Accepts BankAccount interface - works with any implementation
    public boolean deposit(BankAccount account, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Amount must be greater than 0");
            return false;
        }
        BankAccount updated = bank.deposit(account.getId(), amount);
        if (updated == null) {
            System.out.println("Error: Unable to process deposit");
            return false;
        }

        System.out.println("Success! Deposited $" + amount);
        System.out.println("New Balance: $" + updated.getBalance());
        return true;
    }

    // LSP: Accepts BankAccount interface - works with any implementation
    public boolean withdraw(BankAccount account, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Amount must be greater than 0");
            return false;
        }

        if (amount.stripTrailingZeros().scale() > 0) {
            System.out.println("Error: ATM dispenses whole-dollar amounts only");
            return false;
        }

        // SRP: ATM cash availability is handled by CashStore.
        if (cashInventory.getTotalCash().compareTo(amount) < 0) {
            System.out.println("Error: ATM has insufficient cash");
            return false;
        }

        Map<Integer, Integer> dispensed = cashInventory.allocateBills(amount.intValue());
        if (dispensed == null) {
            System.out.println("Error: ATM cannot dispense the requested amount with available bills");
            return false;
        }

        // SRP: balance changes are handled by Bank actor.
        BankAccount updated = bank.withdraw(account.getId(), amount);
        if (updated == null) {
            System.out.println("Error: Insufficient balance");
            return false;
        }

        cashInventory.applyDispense(dispensed);

        System.out.println("Success! Withdrawn $" + amount);
        System.out.println("New Balance: $" + updated.getBalance());
        return true;
    }

    // LSP: Accepts BankAccount interface - works with any implementation
    public boolean transfer(BankAccount fromAccount, String toIban, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Error: Amount must be greater than 0");
            return false;
        }
        BankAccount updated = bank.transfer(fromAccount.getId(), toIban, amount);
        if (updated == null) {
            System.out.println("Error: Transfer failed. Check IBAN and balance.");
            return false;
        }

        System.out.println("Success! Transferred $" + amount + " to IBAN: " + normalizeIban(toIban));
        System.out.println("New Balance: $" + updated.getBalance());
        return true;
    }

    public List<Transaction> getTransactionHistory(BankAccount account) {
        if (account == null || account.getId() == null) {
            return java.util.Collections.emptyList();
        }
        return bank.getTransactionHistory(account.getUserId(), account.getId());
    }

    private String normalizeIban(String iban) {
        if (iban == null) {
            return "";
        }
        return iban.replaceAll("\\s+", "").toUpperCase();
    }

    public boolean printReceipt(String operation, BankAccount account, BigDecimal amount) {
        // SRP: receipt output handled by ReceiptService.
        return receiptPrinter.printReceipt(operation, account, amount);
    }

    public void printAtmStatus() {
        // SRP: status report reads from CashStore/ReceiptService only.
        System.out.println("\n=== ATM Status ===");
        System.out.println("Total cash: $" + cashInventory.getTotalCash());
        System.out.println("Bills:");
        cashInventory.getBillInventorySnapshot().forEach((denom, count) -> System.out.println("  $" + denom + " x " + count));
        System.out.println("Receipt ink units remaining: " + receiptPrinter.getInkUnits());
        System.out.println("Receipt paper sheets remaining: " + receiptPrinter.getPaperSheets());
        System.out.println("Software version: " + SOFTWARE_VERSION);
        System.out.println("==================");
    }

    public Map<Integer, Integer> getBillInventorySnapshot() {
        return cashInventory.getBillInventorySnapshot();
    }

    public int getReceiptInkUnits() {
        return receiptPrinter.getInkUnits();
    }

    public int getReceiptPaperSheets() {
        return receiptPrinter.getPaperSheets();
    }

    public void close() {
        // Close Singleton DatabaseManager
        DatabaseManager.getInstance().close();
    }
}
