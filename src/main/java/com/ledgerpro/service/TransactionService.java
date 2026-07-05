package com.ledgerpro.service;

import com.ledgerpro.dao.TransactionDAO;
import com.ledgerpro.dao.AuditLogDAO;
import com.ledgerpro.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;

public class TransactionService {

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    public void recordTransaction(int userId, int fromAccountId, int toAccountId,
                                  Integer categoryId, String description,
                                  double amount, Date txnDate) throws Exception {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("From and To accounts must be different");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            double currentBalance = transactionDAO.getAccountBalance(conn, fromAccountId);
            if (currentBalance < amount) {
                throw new InsufficientFundsException(
                        "Insufficient balance in account " + fromAccountId +
                                ". Available: " + currentBalance + ", Requested: " + amount);
            }


            int transactionId = transactionDAO.insertTransaction(
                    conn, userId, categoryId, description, amount, txnDate);

            transactionDAO.insertEntry(conn, transactionId, fromAccountId, "DEBIT", amount);
            transactionDAO.insertEntry(conn, transactionId, toAccountId, "CREDIT", amount);

            auditLogDAO.log(conn, userId, "CREATE", "transaction", transactionId,
                    "Moved " + amount + " from account " + fromAccountId + " to " + toAccountId);

            conn.commit();

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }
}