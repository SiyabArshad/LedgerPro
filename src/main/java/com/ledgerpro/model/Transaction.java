package com.ledgerpro.model;

import java.math.BigDecimal;
import java.sql.Date;

public class Transaction {
    private int id;
    private Date txnDate;
    private String description;
    private int debitAccountId;
    private int creditAccountId;
    private BigDecimal amount;

    private String debitAccountName;
    private String creditAccountName;

    public Transaction() {}

    public Transaction(String description, int debitAccountId, int creditAccountId, BigDecimal amount) {
        this.description = description;
        this.debitAccountId = debitAccountId;
        this.creditAccountId = creditAccountId;
        this.amount = amount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Date getTxnDate() { return txnDate; }
    public void setTxnDate(Date txnDate) { this.txnDate = txnDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getDebitAccountId() { return debitAccountId; }
    public void setDebitAccountId(int debitAccountId) { this.debitAccountId = debitAccountId; }
    public int getCreditAccountId() { return creditAccountId; }
    public void setCreditAccountId(int creditAccountId) { this.creditAccountId = creditAccountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDebitAccountName() { return debitAccountName; }
    public void setDebitAccountName(String debitAccountName) { this.debitAccountName = debitAccountName; }
    public String getCreditAccountName() { return creditAccountName; }
    public void setCreditAccountName(String creditAccountName) { this.creditAccountName = creditAccountName; }
}
