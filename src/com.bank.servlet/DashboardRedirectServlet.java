package com.bank.servlet;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Sends each signed-in user back to the dashboard for their own role. */
@WebServlet("/DashboardRedirectServlet")
public class DashboardRedirectServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");

        if ("CUSTOMER".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/dashboard.html");
        } else if ("EMPLOYEE".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/employee-dashboard.html");
        } else {
            response.sendRedirect(request.getContextPath() + "/login.html");
        }
    }
}
