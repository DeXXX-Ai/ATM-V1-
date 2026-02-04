package com.atm;

import java.math.BigDecimal;

public class AtmController {
    private final ATMService service;
    private final AtmView view;

    public AtmController(ATMService service, AtmView view) {
        // MVC (Controller): orchestrates app flow, uses View + Model/Service.
        this.service = service;
        this.view = view;
    }

    public void run() {
        boolean appRunning = true;
        try {
            while (appRunning) {
                view.show("\n============================================");
                view.show("Card inserted successfully.");

                String name = view.prompt("Enter account holder name: ");
                String pin = view.prompt("Enter PIN: ");

                User user = service.login(name, pin);
                if (user == null) {
                    view.show("Error: Invalid name or PIN");
                    continue;
                }

                view.show("\nWelcome, " + user.getName() + "!");
                if ("TECH".equalsIgnoreCase(user.getRole())) {
                    runTechnicianMenu();
                    continue;
                }

                BankAccount account = service.getAccount(user.getId());
                if (account == null) {
                    view.show("Error: No account found");
                    continue;
                }

                view.show("Your IBAN: " + account.getIban());

                boolean loggedIn = true;
                while (loggedIn) {
                    view.show("\n========== ATM Menu ==========");
                    view.show("1. Check Balance");
                    view.show("2. Deposit Money");
                    view.show("3. Withdraw Money");
                    view.show("4. Transfer Money");
                    view.show("5. View Transaction History");
                    view.show("6. Logout / Exit");

                    String choice = view.prompt("Select an option: ");

                    switch (choice) {
                        case "1":
                            service.checkBalance(account);
                            account = service.getAccount(user.getId());
                            break;

                        case "2":
                            handleDeposit(user, account);
                            account = service.getAccount(user.getId());
                            break;

                        case "3":
                            handleWithdraw(user, account);
                            account = service.getAccount(user.getId());
                            break;

                        case "4":
                            handleTransfer(user, account);
                            account = service.getAccount(user.getId());
                            break;

                        case "5":
                            showTransactionHistory(account);
                            break;

                        case "6":
                            view.show("\nLogging out...");
                            loggedIn = false;
                            break;

                        default:
                            view.show("Invalid option. Please try again.");
                    }
                }
            }

        } catch (Exception e) {
            view.show("An error occurred: " + e.getMessage());
        } finally {
            view.close();
            service.close();
        }
    }

    private void handleDeposit(User user, BankAccount account) {
        String input = view.prompt("Enter amount to deposit: $");
        try {
            BigDecimal amount = new BigDecimal(input);
            boolean deposited = service.deposit(account, amount);
            if (deposited) {
                String printChoice = view.prompt("Print receipt? (y/n): ").trim().toLowerCase();
                if (printChoice.startsWith("y")) {
                    if (!service.printReceipt("DEPOSIT", service.getAccount(user.getId()), amount)) {
                        view.show("Unable to print receipt. Please contact a technician.");
                    }
                }
            }
        } catch (Exception e) {
            view.show("Error: Invalid amount");
        }
    }

    private void handleWithdraw(User user, BankAccount account) {
        String input = view.prompt("Enter amount to withdraw: $");
        try {
            BigDecimal amount = new BigDecimal(input);
            boolean withdrawn = service.withdraw(account, amount);
            if (withdrawn) {
                String printChoice = view.prompt("Print receipt? (y/n): ").trim().toLowerCase();
                if (printChoice.startsWith("y")) {
                    if (!service.printReceipt("WITHDRAW", service.getAccount(user.getId()), amount)) {
                        view.show("Unable to print receipt. Please contact a technician.");
                    }
                }
            }
        } catch (Exception e) {
            view.show("Error: Invalid amount");
        }
    }

    private void handleTransfer(User user, BankAccount account) {
        String recipientIban = view.prompt("Enter recipient's IBAN: ").replaceAll("\\s+", "").toUpperCase();
        String input = view.prompt("Enter amount to transfer: $");
        try {
            BigDecimal amount = new BigDecimal(input);
            service.transfer(account, recipientIban, amount);
            service.getAccount(user.getId());
        } catch (Exception e) {
            view.show("Error: Invalid amount");
        }
    }

    private void showTransactionHistory(BankAccount account) {
        view.show("\n=== Transaction History ===");
        var history = service.getTransactionHistory(account);
        history.forEach(tx -> view.show(
                tx.getDate() + " | " + tx.getType() + " | $" + tx.getAmount()));
        if (history.isEmpty()) {
            view.show("No transactions found.");
        }
        view.show("===========================");
    }

    private void runTechnicianMenu() {
        boolean techLoggedIn = true;
        while (techLoggedIn) {
            view.show("\n========== Technician Menu ==========");
            view.show("1. View ATM status (bills, ink & paper)");
            view.show("2. Logout / Exit");

            String choice = view.prompt("Select an option: ");
            switch (choice) {
                case "1":
                    service.printAtmStatus();
                    break;
                case "2":
                    view.show("\nLogging out...");
                    techLoggedIn = false;
                    break;
                default:
                    view.show("Invalid option. Please try again.");
            }
        }
    }
}
