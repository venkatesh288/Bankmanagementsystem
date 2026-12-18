package com.bank.servlet;

import java.io.IOException;
import java.math.BigDecimal;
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

@WebServlet("/AccountServlet")
public class AccountServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("account.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        String empId = (String) request.getSession().getAttribute("employeeId");
        if (empId == null || !"EMPLOYEE".equals(request.getSession().getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String name=request.getParameter("name"), mobile=request.getParameter("mobile"),
               aadhar=request.getParameter("aadhar"), email=request.getParameter("email"),
               password=request.getParameter("password"), address=request.getParameter("address"),
               accountType=request.getParameter("accountType");
        BigDecimal initial;
        try {
            initial = new BigDecimal(request.getParameter("deposit"));
            if (initial.signum() < 0 || initial.scale() > 2) throw new IllegalArgumentException();
            if (name==null || name.isBlank() || mobile==null || aadhar==null || email==null ||
                password==null || password.length()<8 || address==null || accountType==null ||
                !(accountType.equals("Savings") || accountType.equals("Current"))) throw new IllegalArgumentException();
        } catch (Exception ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please check all fields and enter a valid initial deposit and password.");
            return;
        }

        String sql = "INSERT INTO customer(name,mobile,aadhar,email,password,address,account_type,deposit,created_by) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,name.trim()); ps.setString(2,mobile.trim()); ps.setString(3,aadhar.trim());
            ps.setString(4,email.trim().toLowerCase()); ps.setString(5,PasswordUtil.hash(password));
            ps.setString(6,address.trim()); ps.setString(7,accountType); ps.setBigDecimal(8,initial);
            ps.setString(9,empId);
            ps.executeUpdate();
            try (ResultSet keys=ps.getGeneratedKeys()) {
                long accountNo=keys.next()?keys.getLong(1):-1;
                response.getWriter().println("<!doctype html><html><head><meta charset='UTF-8'><link rel='stylesheet' href='css/style.css'></head><body><main class='container'><h1>Account created</h1><p>Customer account number: <strong>"+accountNo+"</strong></p><p>Give this account number to the customer securely.</p><a href='employee-dashboard.html'>Back to employee dashboard</a></main></body></html>");
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            response.sendError(HttpServletResponse.SC_CONFLICT,"Mobile, Aadhaar or email is already registered.");
        } catch (Exception ex) {
            throw new ServletException("Could not create customer account.",ex);
        }
    }
}
