package com.atm;

import java.math.BigDecimal;
import java.util.Map;

public interface CashStore {
    BigDecimal getTotalCash();
    Map<Integer, Integer> getBillInventorySnapshot();
    Map<Integer, Integer> allocateBills(int amount);
    void applyDispense(Map<Integer, Integer> dispensed);
}
