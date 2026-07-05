package com.ledgerpro.servlet;

import com.ledgerpro.dao.AccountDAO;
import com.ledgerpro.model.Account;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/accounts")
public class AccountServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("accounts", accountDAO.getAllWithBalances());
            req.getRequestDispatcher("accounts.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Failed to load accounts", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Account acc = new Account();
            acc.setName(req.getParameter("name"));
            acc.setType(req.getParameter("type"));
            acc.setOpeningBalance(new BigDecimal(req.getParameter("openingBalance")));
            accountDAO.create(acc);
            resp.sendRedirect("accounts");
        } catch (SQLException e) {
            throw new ServletException("Failed to create account", e);
        }
    }
}
