package com.ledgerpro.dao;

import com.ledgerpro.model.Transaction;
import com.ledgerpro.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void record(Transaction txn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM accounts WHERE id IN (?, ?)";
        String insertSql = "INSERT INTO transactions (txn_date, description, debit_account_id, credit_account_id, amount) " +
                            "VALUES (CURRENT_DATE, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setInt(1, txn.getDebitAccountId());
                check.setInt(2, txn.getCreditAccountId());
                ResultSet rs = check.executeQuery();
                rs.next();
                if (rs.getInt(1) != 2) {
                    throw new SQLException("One or both accounts do not exist.");
                }
            }

            try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                insert.setString(1, txn.getDescription());
                insert.setInt(2, txn.getDebitAccountId());
                insert.setInt(3, txn.getCreditAccountId());
                insert.setBigDecimal(4, txn.getAmount());
                insert.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Transaction> getAll() throws SQLException {
        String sql = "SELECT t.*, da.name AS debit_name, ca.name AS credit_name " +
                     "FROM transactions t " +
                     "JOIN accounts da ON da.id = t.debit_account_id " +
                     "JOIN accounts ca ON ca.id = t.credit_account_id " +
                     "ORDER BY t.txn_date DESC, t.id DESC";

        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id"));
                t.setTxnDate(rs.getDate("txn_date"));
                t.setDescription(rs.getString("description"));
                t.setDebitAccountId(rs.getInt("debit_account_id"));
                t.setCreditAccountId(rs.getInt("credit_account_id"));
                t.setAmount(rs.getBigDecimal("amount"));
                t.setDebitAccountName(rs.getString("debit_name"));
                t.setCreditAccountName(rs.getString("credit_name"));
                list.add(t);
            }
        }
        return list;
    }
}
