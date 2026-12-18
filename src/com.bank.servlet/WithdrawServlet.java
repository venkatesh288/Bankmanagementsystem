package com.bank.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import com.bank.service.StaffTransactionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/WithdrawServlet")
public class WithdrawServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException,IOException {
        if (!"EMPLOYEE".equals(request.getSession().getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN); return;
        }
        try {
            long accountNo=Long.parseLong(request.getParameter("accountNumber"));
            BigDecimal amount=new BigDecimal(request.getParameter("amount"));
            BigDecimal balance=StaffTransactionService.perform(
                (String)request.getSession().getAttribute("employeeId"),accountNo,amount,false);
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<!doctype html><html><head><meta charset='UTF-8'><link rel='stylesheet' href='css/style.css'></head><body><main class='container'><h1>Withdrawal completed</h1><p>Account number: "+accountNo+"</p><p>New balance: ₹"+balance+"</p><a href='employee-dashboard.html'>Back to employee dashboard</a></main></body></html>");
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,ex.getMessage());
        } catch (Exception ex) {
            throw new ServletException("Cash transaction failed.",ex);
        }
    }
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response)
            throws ServletException,IOException {
        response.sendRedirect("withdraw.html");
    }
}
