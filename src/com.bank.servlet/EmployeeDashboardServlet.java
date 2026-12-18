package com.bank.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.bank.db.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/EmployeeDashboardServlet")
public class EmployeeDashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
            throws ServletException,IOException {
        if (!"EMPLOYEE".equals(request.getSession().getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN); return;
        }
        String empId=(String)request.getSession().getAttribute("employeeId");
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<!doctype html><html><head><meta charset='UTF-8'><link rel='stylesheet' href='css/style.css'><title>Accounts opened by me</title></head><body><main class='container dashboard-card'><h1>Accounts opened by me</h1><table><tr><th>Account no.</th><th>Name</th><th>Mobile</th><th>Account type</th><th>Balance</th><th>Created</th></tr>");
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("SELECT customer_id,name,mobile,account_type,deposit,created_at FROM customer WHERE created_by=? ORDER BY created_at DESC")) {
            ps.setString(1,empId);
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) response.getWriter().println("<tr><td>"+rs.getLong("customer_id")+"</td><td>"+escape(rs.getString("name"))+"</td><td>"+escape(rs.getString("mobile"))+"</td><td>"+escape(rs.getString("account_type"))+"</td><td>₹"+rs.getBigDecimal("deposit")+"</td><td>"+rs.getTimestamp("created_at")+"</td></tr>");
            }
        } catch(Exception ex) { throw new ServletException("Could not load employee account list.",ex); }
        response.getWriter().println("</table><p><a href='employee-dashboard.html'>Back to dashboard</a></p></main></body></html>");
    }
    private static String escape(String s) {
        if(s==null)return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
    }
}
