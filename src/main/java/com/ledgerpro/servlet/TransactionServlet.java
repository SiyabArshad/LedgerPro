package com.ledgerpro.servlet;

import com.ledgerpro.dao.AccountDAO;
import com.ledgerpro.dao.TransactionDAO;
import com.ledgerpro.model.Transaction;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/transactions")
public class TransactionServlet extends HttpServlet {

    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("transactions", transactionDAO.getAll());
            req.setAttribute("accounts", accountDAO.getAllWithBalances());
            req.getRequestDispatcher("transactions.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Failed to load transactions", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int debitId = Integer.parseInt(req.getParameter("debitAccountId"));
            int creditId = Integer.parseInt(req.getParameter("creditAccountId"));

            if (debitId == creditId) {
                req.setAttribute("error", "Debit and credit accounts must be different.");
                doGet(req, resp);
                return;
            }

            Transaction txn = new Transaction(
                    req.getParameter("description"),
                    debitId,
                    creditId,
                    new BigDecimal(req.getParameter("amount")));

            transactionDAO.record(txn);
            resp.sendRedirect("transactions");
        } catch (SQLException e) {
            throw new ServletException("Failed to record transaction", e);
        }
    }
}
