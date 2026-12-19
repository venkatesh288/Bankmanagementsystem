package com.bank.servlet;

import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Server-side role enforcement; hiding a page link is never treated as security. */
@WebFilter(urlPatterns = {
    "/AccountServlet", "/DepositServlet", "/WithdrawServlet", "/TransferServlet",
    "/LoanServlet", "/LoanRepaymentServlet", "/TransactionServlet", "/ProfileServlet", "/EmployeeDashboardServlet",
    "/BlockCardServlet", "/ChangePasswordServlet", "/CustomerComplaintServlet", "/LoanApprovalServlet"
})
public class RoleAuthorizationFilter implements Filter {
    @Override public void init(FilterConfig config) { }
    @Override public void destroy() { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");
        String path = req.getServletPath();

        boolean customerAllowed = "CUSTOMER".equals(role)
            && ("/TransactionServlet".equals(path) || "/ProfileServlet".equals(path)
                || "/LoanServlet".equals(path) || "/LoanRepaymentServlet".equals(path) || "/BlockCardServlet".equals(path)
                || "/ChangePasswordServlet".equals(path) || "/CustomerComplaintServlet".equals(path));
        boolean employeeAllowed = "EMPLOYEE".equals(role)
            && ("/AccountServlet".equals(path) || "/DepositServlet".equals(path)
                || "/WithdrawServlet".equals(path) || "/EmployeeDashboardServlet".equals(path)
                || "/LoanApprovalServlet".equals(path));
        if (customerAllowed || employeeAllowed) {
            chain.doFilter(request, response);
            return;
        }

        // Give customers a friendly branch-service message instead of Tomcat's raw 403 page.
        if ("CUSTOMER".equals(role)
                && ("/DepositServlet".equals(path) || "/WithdrawServlet".equals(path))) {
            String service = "/DepositServlet".equals(path) ? "deposit" : "withdrawal";
            res.sendRedirect(req.getContextPath() + "/branch-service.html?service=" + service);
            return;
        }

        if ("EMPLOYEE".equals(role)) res.sendRedirect(req.getContextPath() + "/employee-login.html");
        else if ("CUSTOMER".equals(role)) res.sendError(HttpServletResponse.SC_FORBIDDEN, "This action is not available for customer accounts.");
        else res.sendRedirect(req.getContextPath() + "/login.html");
    }
}