package com.bank.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bank.db.DBConnection;
import com.bank.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accountText = request.getParameter("accountNumber");
        String password = request.getParameter("password");
        if (accountText == null || password == null || accountText.isBlank() || password.isBlank()) {
            response.sendRedirect("login.html?error=missing");
            return;
        }

        final long accountNumber;
        try {
            accountNumber = Long.parseLong(accountText.trim());
            if (accountNumber <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            response.sendRedirect("login.html?error=invalid");
            return;
        }

        String sql = "SELECT customer_id,email,password FROM customer WHERE customer_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(password, rs.getString("password"))) {
                    response.sendRedirect("login.html?error=invalid");
                    return;
                }

                String stored = rs.getString("password");
                if (!PasswordUtil.isBcryptHash(stored)) {
                    try (PreparedStatement upgrade = con.prepareStatement(
                            "UPDATE customer SET password=? WHERE customer_id=? AND password=?")) {
                        upgrade.setString(1, PasswordUtil.hash(password));
                        upgrade.setLong(2, accountNumber);
                        upgrade.setString(3, stored);
                        upgrade.executeUpdate();
                    }
                }

                HttpSession old = request.getSession(false);
                if (old != null) old.invalidate();
                HttpSession session = request.getSession(true);
                request.changeSessionId();
                session.setAttribute("role", "CUSTOMER");
                session.setAttribute("customerId", accountNumber);
                session.setAttribute("email", rs.getString("email"));
                response.sendRedirect("dashboard.html");
            }
        } catch (SQLException ex) {
            throw new ServletException("Customer login could not be completed.", ex);
        }
    }
}
