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

@WebServlet("/EmployeeLoginServlet")
public class EmployeeLoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String empId = request.getParameter("empId");
        String password = request.getParameter("password");
        if (empId == null || empId.isBlank() || password == null || password.isBlank()) {
            response.sendRedirect("employee-login.html?error=missing");
            return;
        }
        String sql = "SELECT emp_id,name,password_hash,branch FROM employees WHERE emp_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    response.sendRedirect("employee-login.html?error=invalid");
                    return;
                }
                HttpSession previous = request.getSession(false);
                if (previous != null) previous.invalidate();
                HttpSession session = request.getSession(true);
                request.changeSessionId();
                session.setAttribute("role", "EMPLOYEE");
                session.setAttribute("employeeId", rs.getString("emp_id"));
                session.setAttribute("employeeName", rs.getString("name"));
                session.setAttribute("branch", rs.getString("branch"));
                response.sendRedirect("employee-dashboard.html");
            }
        } catch (Exception ex) {
            throw new ServletException("Employee login could not be completed.", ex);
        }
    }
}
