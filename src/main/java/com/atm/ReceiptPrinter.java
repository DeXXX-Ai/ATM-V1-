package com.atm;

import java.math.BigDecimal;

public class ReceiptPrinter implements ReceiptService {
    private int inkUnits = 50;
    private int paperSheets = 50;

    @Override
    public boolean printReceipt(String operation, BankAccount account, BigDecimal amount) {
        // SRP: receipt formatting/consumption lives here.
        if (inkUnits <= 0) {
            System.out.println("Unable to print receipt: printer is out of ink.");
            return false;
        }

        if (paperSheets <= 0) {
            System.out.println("Unable to print receipt: printer is out of paper.");
            return false;
        }

        inkUnits--;
        paperSheets--;

        System.out.println("\n----- Receipt -----");
        System.out.println("Operation: " + operation);
        System.out.println("Account: " + account.getAccountNumber());
        System.out.println("IBAN: " + account.getIban());
        System.out.println("Amount: $" + amount);
        System.out.println("Balance: $" + account.getBalance());
        System.out.println("-------------------");
        return true;
    }

    @Override
    public int getInkUnits() {
        return inkUnits;
    }

    @Override
    public int getPaperSheets() {
        return paperSheets;
    }
}
