package com.bank.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.bank.db.DBConnection;
import com.bank.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Employee profile and secure password-change page. */
@WebServlet("/EmployeeProfileServlet")
public class EmployeeProfileServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"EMPLOYEE".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/employee-login.html");
            return;
        }

        String empId = (String) session.getAttribute("employeeId");
        String sql = "SELECT emp_id,name,branch FROM employees WHERE emp_id=?";
        response.setContentType("text/html;charset=UTF-8");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Employee profile not found.");
                    return;
                }
                String name = escape(rs.getString("name"));
                String branch = escape(rs.getString("branch"));
                String id = escape(rs.getString("emp_id"));
                response.getWriter().println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'><title>Employee Profile | ABC Bank</title><link rel='stylesheet' href='css/style.css'></head><body><nav class='navbar'><div class='bankname'>ABC BANK <span class='staff-tag'>STAFF</span></div><div class='navmenu'><a href='employee-dashboard.html'>Dashboard</a> <a href='LogoutServlet'>Logout</a></div></nav><main class='container dashboard-card'><p class='eyebrow'>EMPLOYEE ACCOUNT</p><h1>My Profile</h1><div class='profile-details'><p><strong>Employee ID:</strong> " + id + "</p><p><strong>Name:</strong> " + name + "</p><p><strong>Branch:</strong> " + branch + "</p></div><h2>Change Password</h2><p>Use a strong password with at least 8 characters.</p><form method='post' action='EmployeeProfileServlet' class='form-card'><label for='currentPassword'>Current password</label><input id='currentPassword' name='currentPassword' type='password' required autocomplete='current-password'><label for='newPassword'>New password</label><input id='newPassword' name='newPassword' type='password' minlength='8' required autocomplete='new-password'><label for='confirmPassword'>Confirm new password</label><input id='confirmPassword' name='confirmPassword' type='password' minlength='8' required autocomplete='new-password'><button type='submit' class='action-link'>Update Password</button></form><p><a href='employee-dashboard.html'>Back to dashboard</a></p></main></body></html>");
            }
        } catch (Exception ex) {
            throw new ServletException("Could not load employee profile.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"EMPLOYEE".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/employee-login.html");
            return;
        }
        String current = request.getParameter("currentPassword");
        String next = request.getParameter("newPassword");
        String confirm = request.getParameter("confirmPassword");
        if (current == null || next == null || confirm == null || next.length() < 8 || !next.equals(confirm)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Enter all passwords, make the new password at least 8 characters, and confirm it correctly.");
            return;
        }

        String empId = (String) session.getAttribute("employeeId");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement find = con.prepareStatement("SELECT password_hash FROM employees WHERE emp_id=?")) {
            find.setString(1, empId);
            try (ResultSet rs = find.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(current, rs.getString("password_hash"))) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Current password is incorrect.");
                    return;
                }
            }
            try (PreparedStatement update = con.prepareStatement("UPDATE employees SET password_hash=? WHERE emp_id=?")) {
                update.setString(1, PasswordUtil.hash(next));
                update.setString(2, empId);
                update.executeUpdate();
            }
            response.sendRedirect(request.getContextPath() + "/EmployeeProfileServlet?updated=1");
        } catch (Exception ex) {
            throw new ServletException("Could not update employee password.", ex);
        }
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}