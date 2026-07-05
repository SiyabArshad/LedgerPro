package com.ledgerpro.model;

import java.math.BigDecimal;

public class Account {
    private int id;
    private String name;
    private String type;          // ASSET, LIABILITY, EQUITY, INCOME, EXPENSE
    private BigDecimal openingBalance;
    private BigDecimal currentBalance; // computed, not persisted

    public Account() {}

    public Account(int id, String name, String type, BigDecimal openingBalance) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.openingBalance = openingBalance;
    }

    public boolean isDebitNormal() {
        return type.equals("ASSET") || type.equals("EXPENSE");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(BigDecimal openingBalance) { this.openingBalance = openingBalance; }
    public BigDecimal getCurrentBalance() { return currentBalance; }
    public void setCurrentBalance(BigDecimal currentBalance) { this.currentBalance = currentBalance; }
}
