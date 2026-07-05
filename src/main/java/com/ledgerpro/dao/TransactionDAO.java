package com.ledgerpro.dao;

import java.sql.*;

public class TransactionDAO {

    public int insertTransaction(Connection conn, int userId, Integer categoryId,
                                 String description, double amount, Date txnDate) throws SQLException {
        String sql = "INSERT INTO transactions (user_id, category_id, description, amount, transaction_date) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING transaction_id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            if (categoryId != null) ps.setInt(2, categoryId); else ps.setNull(2, Types.INTEGER);
            ps.setString(3, description);
            ps.setDouble(4, amount);
            ps.setDate(5, txnDate);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("transaction_id");
            }
        }
    }

    public void insertEntry(Connection conn, int transactionId, int accountId,
                            String entryType, double amount) throws SQLException {
        String sql = "INSERT INTO transaction_entries (transaction_id, account_id, entry_type, amount) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transactionId);
            ps.setInt(2, accountId);
            ps.setString(3, entryType);
            ps.setDouble(4, amount);
            ps.executeUpdate();
        }
    }

    public double getAccountBalance(Connection conn, int accountId) throws SQLException {
        String sql =
                "SELECT a.opening_balance " +
                        "  + COALESCE(SUM(CASE WHEN te.entry_type='CREDIT' THEN te.amount ELSE 0 END),0) " +
                        "  - COALESCE(SUM(CASE WHEN te.entry_type='DEBIT' THEN te.amount ELSE 0 END),0) AS balance " +
                        "FROM accounts a " +
                        "LEFT JOIN transaction_entries te ON te.account_id = a.account_id " +
                        "WHERE a.account_id = ? " +
                        "GROUP BY a.opening_balance";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("balance") : 0.0;
            }
        }
    }
}