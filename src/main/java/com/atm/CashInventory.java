package com.atm;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class CashInventory implements CashStore {
    private final Map<Integer, Integer> billInventory = new LinkedHashMap<>();
    private BigDecimal totalCash = BigDecimal.ZERO;

    public CashInventory() {
        // SRP: manages only ATM cash state and allocation.
        initializeBills();
        refreshTotalCash();
    }

    private void initializeBills() {
        billInventory.put(100, 300);
        billInventory.put(50, 400);
        billInventory.put(20, 800);
        billInventory.put(10, 1000);
        billInventory.put(5, 1200);
        billInventory.put(1, 18000);
    }

    @Override
    public BigDecimal getTotalCash() {
        refreshTotalCash();
        return totalCash;
    }

    @Override
    public Map<Integer, Integer> getBillInventorySnapshot() {
        return Collections.unmodifiableMap(billInventory);
    }

    @Override
    public Map<Integer, Integer> allocateBills(int amount) {
        // SRP: bill allocation logic is isolated here.
        int remaining = amount;
        Map<Integer, Integer> allocation = new LinkedHashMap<>();
        for (Integer denom : billInventory.keySet()) {
            int available = billInventory.get(denom);
            int needed = remaining / denom;
            int use = Math.min(needed, available);
            if (use > 0) {
                allocation.put(denom, use);
                remaining -= use * denom;
            }
        }
        return remaining == 0 ? allocation : null;
    }

    @Override
    public void applyDispense(Map<Integer, Integer> dispensed) {
        dispensed.forEach((denom, count) -> billInventory.put(denom, billInventory.get(denom) - count));
        refreshTotalCash();
    }

    private void refreshTotalCash() {
        long total = 0L;
        for (Map.Entry<Integer, Integer> entry : billInventory.entrySet()) {
            total += (long) entry.getKey() * entry.getValue();
        }
        totalCash = BigDecimal.valueOf(total);
    }
}
