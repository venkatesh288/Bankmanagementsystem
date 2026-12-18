package com.bank.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bank.db.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/LoanApprovalServlet")
public class LoanApprovalServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!"EMPLOYEE".equals(req.getSession().getAttribute("role"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        res.setContentType("text/html;charset=UTF-8");
        res.getWriter().println("<!doctype html><html><head><meta charset='UTF-8'>"
                + "<link rel='stylesheet' href='css/style.css'><title>Loan approvals</title>"
                + "</head><body><main class='container dashboard-card'><h1>Pending loan applications</h1>"
                + "<table><tr><th>Loan ID</th><th>Customer email</th><th>Type</th><th>Amount</th>"
                + "<th>Applied</th><th>Decision</th></tr>");

        try (Connection c = DBConnection.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT loan_id, customer_email, loan_type, loan_amount, created_at "
                     + "FROM loan WHERE status='Pending' ORDER BY created_at")) {
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    long id = r.getLong("loan_id");
                    res.getWriter().println("<tr><td>" + id + "</td><td>"
                            + escape(r.getString("customer_email")) + "</td><td>"
                            + escape(r.getString("loan_type")) + "</td><td>₹"
                            + r.getBigDecimal("loan_amount") + "</td><td>"
                            + r.getTimestamp("created_at") + "</td><td>"
                            + "<form method='post' action='LoanApprovalServlet'>"
                            + "<input type='hidden' name='loanId' value='" + id + "'>"
                            + "<button name='decision' value='Approved'>Approve and Credit</button>"
                            + "<button name='decision' value='Rejected'>Reject</button>"
                            + "</form></td></tr>");
                }
            }
        } catch (Exception e) {
            throw new ServletException("Could not load loan applications.", e);
        }

        res.getWriter().println("</table><p><a href='employee-dashboard.html'>Back to dashboard</a></p>"
                + "</main></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!"EMPLOYEE".equals(req.getSession().getAttribute("role"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String decision = req.getParameter("decision");
        long loanId;
        try {
            loanId = Long.parseLong(req.getParameter("loanId"));
        } catch (Exception e) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid loan ID.");
            return;
        }
        if (!"Approved".equals(decision) && !"Rejected".equals(decision)) {
            res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid decision.");
            return;
        }

        String employeeId = (String) req.getSession().getAttribute("employeeId");
        if (employeeId == null || employeeId.isBlank()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Employee session is missing.");
            return;
        }

        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String customerEmail;
                BigDecimal amount;
                try (PreparedStatement lockLoan = c.prepareStatement(
                        "SELECT customer_email, loan_amount, status FROM loan WHERE loan_id=? FOR UPDATE")) {
                    lockLoan.setLong(1, loanId);
                    try (ResultSet rs = lockLoan.executeQuery()) {
                        if (!rs.next()) {
                            c.rollback();
                            res.sendError(HttpServletResponse.SC_NOT_FOUND, "Loan application not found.");
                            return;
                        }
                        if (!"Pending".equalsIgnoreCase(rs.getString("status"))) {
                            c.rollback();
                            res.sendError(HttpServletResponse.SC_CONFLICT, "This loan has already been processed.");
                            return;
                        }
                        customerEmail = rs.getString("customer_email");
                        amount = rs.getBigDecimal("loan_amount");
                    }
                }

                if ("Approved".equals(decision)) {
                    if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new SQLException("Loan amount must be greater than zero.");
                    }

                    BigDecimal newBalance;
                    try (PreparedStatement updateCustomer = c.prepareStatement(
                            "UPDATE customer SET deposit = deposit + ? WHERE email=?")) {
                        updateCustomer.setBigDecimal(1, amount);
                        updateCustomer.setString(2, customerEmail);
                        if (updateCustomer.executeUpdate() != 1) {
                            throw new SQLException("Customer account was not found for this loan.");
                        }
                    }

                    try (PreparedStatement getBalance = c.prepareStatement(
                            "SELECT deposit FROM customer WHERE email=?")) {
                        getBalance.setString(1, customerEmail);
                        try (ResultSet rs = getBalance.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Could not read updated customer balance.");
                            newBalance = rs.getBigDecimal("deposit");
                        }
                    }

                    try (PreparedStatement insertTransaction = c.prepareStatement(
                            "INSERT INTO transactions "
                            + "(customer_email, transaction_type, amount, current_balance, performed_by) "
                            + "VALUES (?, 'Loan Credit', ?, ?, ?)")) {
                        insertTransaction.setString(1, customerEmail);
                        insertTransaction.setBigDecimal(2, amount);
                        insertTransaction.setBigDecimal(3, newBalance);
                        insertTransaction.setString(4, employeeId);
                        insertTransaction.executeUpdate();
                    }
                }

                try (PreparedStatement updateLoan = c.prepareStatement(
                        "UPDATE loan SET status=? WHERE loan_id=? AND status='Pending'")) {
                    updateLoan.setString(1, decision);
                    updateLoan.setLong(2, loanId);
                    if (updateLoan.executeUpdate() != 1) {
                        throw new SQLException("Loan status changed before this decision could be saved.");
                    }
                }

                c.commit();
                res.sendRedirect("LoanApprovalServlet");
            } catch (Exception e) {
                try { c.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignored) { }
            }
        } catch (Exception e) {
            throw new ServletException("Could not process loan decision. No balance or loan changes were committed.", e);
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
