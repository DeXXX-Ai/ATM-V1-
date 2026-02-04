package com.atm;

import java.math.BigDecimal;

public interface ReceiptService {
    boolean printReceipt(String operation, BankAccount account, BigDecimal amount);
    int getInkUnits();
    int getPaperSheets();
}
