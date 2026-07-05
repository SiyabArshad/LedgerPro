package com.ledgerpro.controller;

import com.ledgerpro.service.TransactionService;
import com.ledgerpro.service.InsufficientFundsException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Date;

@WebServlet("/transaction/add")
public class TransactionServlet extends HttpServlet {

    private final TransactionService transactionService = new TransactionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Just forward to the form page
        req.getRequestDispatcher("add-transaction.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            resp.sendRedirect("login.jsp");
            return;
        }

        try {
            int fromAccountId = Integer.parseInt(req.getParameter("fromAccountId"));
            int toAccountId = Integer.parseInt(req.getParameter("toAccountId"));
            String categoryIdParam = req.getParameter("categoryId");
            Integer categoryId = (categoryIdParam != null && !categoryIdParam.isEmpty())
                    ? Integer.parseInt(categoryIdParam) : null;
            String description = req.getParameter("description");
            double amount = Double.parseDouble(req.getParameter("amount"));
            Date txnDate = Date.valueOf(req.getParameter("transactionDate"));

            transactionService.recordTransaction(
                    userId, fromAccountId, toAccountId, categoryId, description, amount, txnDate);

            session.setAttribute("successMessage", "Transaction recorded successfully.");
            resp.sendRedirect("ledger");

        } catch (InsufficientFundsException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.getRequestDispatcher("add-transaction.jsp").forward(req, resp);

        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", "Invalid input: " + e.getMessage());
            req.getRequestDispatcher("add-transaction.jsp").forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("errorMessage", "Something went wrong. Please try again.");
            e.printStackTrace();
            req.getRequestDispatcher("add-transaction.jsp").forward(req, resp);
        }
    }
}