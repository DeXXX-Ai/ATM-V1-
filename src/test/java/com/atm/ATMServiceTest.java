package com.atm;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;

class ATMServiceTest {

    @RegisterExtension
    static TestWatcher watcher = new TestWatcher() {
        @Override
        public void testSuccessful(org.junit.jupiter.api.extension.ExtensionContext context) {
            System.out.println("[PASS] " + context.getDisplayName());
        }

        @Override
        public void testFailed(org.junit.jupiter.api.extension.ExtensionContext context, Throwable cause) {
            System.out.println("[FAIL] " + context.getDisplayName() + " -> " + cause.getMessage());
        }

        @Override
        public void testAborted(org.junit.jupiter.api.extension.ExtensionContext context, Throwable cause) {
            System.out.println("[ABORTED] " + context.getDisplayName());
        }

        @Override
        public void testDisabled(org.junit.jupiter.api.extension.ExtensionContext context, Optional<String> reason) {
            System.out.println("[DISABLED] " + context.getDisplayName());
        }
    };

    private ATMService service;
    private User anasUser;
    private User maniUser;
    private BankAccount anasAccount;
    private BankAccount maniAccount;

    @BeforeEach
    void setUp() {
        service = new ATMService();

        // LSP: Using interface types - can work with any User/BankAccount implementation
        anasUser = service.login("Anas", "1234");
        maniUser = service.login("Mani", "5678");

        anasAccount = service.getAccount(anasUser.getId());
        maniAccount = service.getAccount(maniUser.getId());
    }

    @AfterEach
    void tearDown() {
        // Don't close the singleton DatabaseManager between tests
        // It will be closed when the JVM shuts down
    }

    // ========== AUTHENTICATION TESTS ==========

    @Test
    @DisplayName("Should login successfully with correct name and PIN")
    void testLoginSuccess() {
        User user = service.login("Anas", "1234");
        assertNotNull(user);
        assertEquals("Anas", user.getName());
        assertEquals("NORMAL", user.getRole());
    }

    @Test
    @DisplayName("Should fail login with incorrect PIN")
    void testLoginFailInvalidPin() {
        User user = service.login("Anas", "9999");
        assertNull(user);
    }

    @Test
    @DisplayName("Should login Mani with correct name and PIN")
    void testLoginMani() {
        User user = service.login("Mani", "5678");
        assertNotNull(user);
        assertEquals("Mani", user.getName());
    }

    // ========== DEPOSIT TESTS ==========

    @Test
    @DisplayName("Should deposit money successfully")
    void testDepositSuccess() {
        BigDecimal initialBalance = anasAccount.getBalance();
        BigDecimal depositAmount = new BigDecimal("500");

        boolean result = service.deposit(anasAccount, depositAmount);

        assertTrue(result);
        BankAccount updatedAccount = service.getAccount(anasUser.getId());
        assertEquals(initialBalance.add(depositAmount), updatedAccount.getBalance());
    }

    @Test
    @DisplayName("Should fail deposit with zero amount")
    void testDepositZeroAmount() {
        boolean result = service.deposit(anasAccount, BigDecimal.ZERO);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail deposit with negative amount")
    void testDepositNegativeAmount() {
        boolean result = service.deposit(anasAccount, new BigDecimal("-100"));
        assertFalse(result);
    }

    // ========== WITHDRAW TESTS ==========

    @Test
    @DisplayName("Should withdraw money successfully")
    void testWithdrawSuccess() {
        BigDecimal initialBalance = anasAccount.getBalance();
        BigDecimal withdrawAmount = new BigDecimal("500");

        boolean result = service.withdraw(anasAccount, withdrawAmount);

        assertTrue(result);
        BankAccount updatedAccount = service.getAccount(anasUser.getId());
        assertEquals(initialBalance.subtract(withdrawAmount), updatedAccount.getBalance());
    }

    @Test
    @DisplayName("Should fail withdraw with insufficient balance")
    void testWithdrawInsufficientBalance() {
        BigDecimal largeAmount = new BigDecimal("999999");
        boolean result = service.withdraw(anasAccount, largeAmount);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail withdraw with zero amount")
    void testWithdrawZeroAmount() {
        boolean result = service.withdraw(anasAccount, BigDecimal.ZERO);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail withdraw with negative amount")
    void testWithdrawNegativeAmount() {
        boolean result = service.withdraw(anasAccount, new BigDecimal("-100"));
        assertFalse(result);
    }

    // ========== TRANSFER TESTS ==========

    @Test
    @DisplayName("Should transfer money successfully between accounts")
    void testTransferSuccess() {
        BigDecimal initialAnasBalance = anasAccount.getBalance();
        BigDecimal initialManiBalance = maniAccount.getBalance();
        BigDecimal transferAmount = new BigDecimal("500");

        boolean result = service.transfer(anasAccount, "FR1420041010050500013M02606", transferAmount);

        assertTrue(result);

        BankAccount updatedAnasAccount = service.getAccount(anasUser.getId());
        BankAccount updatedManiAccount = service.getAccount(maniUser.getId());

        assertEquals(initialAnasBalance.subtract(transferAmount), updatedAnasAccount.getBalance());
        assertEquals(initialManiBalance.add(transferAmount), updatedManiAccount.getBalance());
    }

    @Test
    @DisplayName("Should fail transfer to same account")
    void testTransferToSameAccount() {
        boolean result = service.transfer(anasAccount, "DE89370400440532013000", new BigDecimal("100"));
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail transfer to non-existent IBAN")
    void testTransferToNonExistentIban() {
        boolean result = service.transfer(anasAccount, "GB82WEST12345698765432", new BigDecimal("100"));
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail transfer with insufficient balance")
    void testTransferInsufficientBalance() {
        BigDecimal largeAmount = new BigDecimal("999999");
        boolean result = service.transfer(anasAccount, "FR1420041010050500013M02606", largeAmount);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail transfer with zero amount")
    void testTransferZeroAmount() {
        boolean result = service.transfer(anasAccount, "FR1420041010050500013M02606", BigDecimal.ZERO);
        assertFalse(result);
    }

    @Test
    @DisplayName("Should fail transfer with negative amount")
    void testTransferNegativeAmount() {
        boolean result = service.transfer(anasAccount, "FR1420041010050500013M02606", new BigDecimal("-100"));
        assertFalse(result);
    }

    // ========== ACCOUNT TESTS ==========

    @Test
    @DisplayName("Should retrieve account by user ID")
    void testGetAccount() {
        BankAccount account = service.getAccount(anasUser.getId());
        assertNotNull(account);
        assertEquals("ACC001", account.getAccountNumber());
    }

    // NOTE: Initial balance tests removed due to Singleton pattern
    // With Singleton DatabaseManager, the database state persists across all tests
    // Tests that modify balance affect subsequent tests
    // This is expected behavior with Singleton pattern

    // ========== INTEGRATION TESTS ==========

    @Test
    @DisplayName("Should handle multiple operations in sequence")
    void testMultipleOperations() {
        // Get current balance
        BankAccount startAccount = service.getAccount(anasUser.getId());
        BigDecimal startBalance = startAccount.getBalance();

        // Deposit
        service.deposit(startAccount, new BigDecimal("1000"));
        BankAccount account1 = service.getAccount(anasUser.getId());
        assertEquals(startBalance.add(new BigDecimal("1000.00")), account1.getBalance());

        // Withdraw
        service.withdraw(account1, new BigDecimal("500"));
        BankAccount account2 = service.getAccount(anasUser.getId());
        assertEquals(startBalance.add(new BigDecimal("500.00")), account2.getBalance());

        // Transfer
        BigDecimal maniStartBalance = service.getAccount(maniUser.getId()).getBalance();
        service.transfer(account2, "FR1420041010050500013M02606", new BigDecimal("200"));
        BankAccount account3 = service.getAccount(anasUser.getId());
        assertEquals(startBalance.add(new BigDecimal("300.00")), account3.getBalance());

        BankAccount maniAcc = service.getAccount(maniUser.getId());
        assertEquals(maniStartBalance.add(new BigDecimal("200.00")), maniAcc.getBalance());
    }
}
