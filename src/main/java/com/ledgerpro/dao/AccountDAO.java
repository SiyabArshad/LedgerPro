package com.ledgerpro.dao;

import com.ledgerpro.model.Account;
import com.ledgerpro.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public List<Account> getAllWithBalances() throws SQLException {
        String sql =
            "SELECT a.id, a.name, a.type, a.opening_balance, " +
            "  COALESCE(SUM(CASE WHEN t.debit_account_id = a.id THEN t.amount ELSE 0 END), 0) AS total_debits, " +
            "  COALESCE(SUM(CASE WHEN t.credit_account_id = a.id THEN t.amount ELSE 0 END), 0) AS total_credits " +
            "FROM accounts a " +
            "LEFT JOIN transactions t ON t.debit_account_id = a.id OR t.credit_account_id = a.id " +
            "GROUP BY a.id, a.name, a.type, a.opening_balance " +
            "ORDER BY a.id";

        List<Account> accounts = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Account acc = new Account(
                        rs.getInt("id"), rs.getString("name"), rs.getString("type"),
                        rs.getBigDecimal("opening_balance"));

                BigDecimal debits = rs.getBigDecimal("total_debits");
                BigDecimal credits = rs.getBigDecimal("total_credits");

                BigDecimal balance = acc.isDebitNormal()
                        ? acc.getOpeningBalance().add(debits).subtract(credits)
                        : acc.getOpeningBalance().add(credits).subtract(debits);

                acc.setCurrentBalance(balance);
                accounts.add(acc);
            }
        }
        return accounts;
    }

    public void create(Account acc) throws SQLException {
        String sql = "INSERT INTO accounts (name, type, opening_balance) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, acc.getName());
            ps.setString(2, acc.getType());
            ps.setBigDecimal(3, acc.getOpeningBalance());
            ps.executeUpdate();
        }
    }
}
