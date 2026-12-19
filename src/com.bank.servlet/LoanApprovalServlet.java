package com.bank.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
            res.sendError(HttpServletResponse.SC_FORBIDDEN); return;
        }
        res.setContentType("text/html;charset=UTF-8");
        var out=res.getWriter();
        out.println("<!doctype html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
            +"<link rel='stylesheet' href='css/style.css?v=abc-premium-20261219'><title>Loan approvals</title></head><body>"
            +"<nav class='navbar'><div class='bankname'>ABC BANK · STAFF</div><div class='navmenu'><a href='employee-dashboard.html'>Dashboard</a><a href='LogoutServlet'>Logout</a></div></nav>"
            +"<main class='container'><p class='eyebrow'>CREDIT OPERATIONS</p><h1>Review loan applications</h1>"
            +"<p>Enter the annual interest rate and repayment period before approving each loan. EMI is calculated using the reducing-balance method.</p>"
            +"<div class='info-note'>Approved loans are credited once. Monthly repayments are collected from the customer's available account balance.</div>"
            +"<div style='overflow-x:auto'><table><tr><th>Loan ID</th><th>Customer</th><th>Loan type</th><th>Amount</th><th>Applied</th><th>Status &amp; repayment terms</th><th>Action</th></tr>");
        try(Connection c=DBConnection.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT loan_id,customer_email,loan_type,loan_amount,created_at,status,interest_rate,tenure_months,emi_amount,outstanding_balance,next_due_date FROM loan ORDER BY created_at DESC");
            ResultSet r=p.executeQuery()){
            boolean any=false;
            while(r.next()){
                any=true; long id=r.getLong("loan_id"); String status=r.getString("status");
                out.println("<tr><td>"+id+"</td><td>"+esc(r.getString("customer_email"))+"</td><td>"+esc(r.getString("loan_type"))+"</td><td>₹"+r.getBigDecimal("loan_amount")+"</td><td>"+r.getTimestamp("created_at")+"</td><td><b>"+esc(status)+"</b>");
                if("Approved".equalsIgnoreCase(status)||"Completed".equalsIgnoreCase(status)){
                    out.println("<br>Interest: "+r.getBigDecimal("interest_rate")+"% p.a."
                      +"<br>Tenure: "+r.getInt("tenure_months")+" months"
                      +"<br>Monthly EMI: ₹"+r.getBigDecimal("emi_amount")
                      +"<br>Outstanding: ₹"+r.getBigDecimal("outstanding_balance")
                      +"<br>Next due: "+(r.getDate("next_due_date")==null?"Completed":r.getDate("next_due_date").toString()));
                }else if("Pending".equalsIgnoreCase(status)){out.println("<br>Awaiting staff decision.");}
                out.println("</td><td>");
                if("Pending".equalsIgnoreCase(status)){
                    out.println("<form method='post' action='LoanApprovalServlet' style='min-width:230px'>"
                      +"<input type='hidden' name='loanId' value='"+id+"'>"
                      +"<label>Annual interest rate (%)</label><input type='number' name='interestRate' min='0' max='50' step='0.01' placeholder='e.g. 10.5' required>"
                      +"<label>Repayment period (months)</label><input type='number' name='tenureMonths' min='1' max='360' placeholder='e.g. 24' required>"
                      +"<button name='decision' value='Approved'>Approve &amp; credit</button> "
                      +"<button class='secondary-button' name='decision' value='Rejected' formnovalidate>Reject</button></form>");
                }else{out.println("<span class='staff-tag'>PROCESSED</span>");}
                out.println("</td></tr>");
            }
            if(!any)out.println("<tr><td colspan='7'>No loan applications found.</td></tr>");
        }catch(Exception e){throw new ServletException("Could not load loan applications.",e);}
        out.println("</table></div><p><a class='text-link' href='employee-dashboard.html'>Back to employee dashboard</a></p></main></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        if(!"EMPLOYEE".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
        String decision=req.getParameter("decision");
        long loanId; try{loanId=Long.parseLong(req.getParameter("loanId"));}catch(Exception e){res.sendError(400,"Invalid loan ID");return;}
        if(!"Approved".equals(decision)&&!"Rejected".equals(decision)){res.sendError(400,"Invalid decision");return;}
        String employeeId=(String)req.getSession().getAttribute("employeeId");
        if(employeeId==null||employeeId.isBlank()){res.sendError(403);return;}

        BigDecimal rate=null,emi=null;
        int months=0;
        if("Approved".equals(decision)){
            try{
                rate=new BigDecimal(req.getParameter("interestRate"));
                months=Integer.parseInt(req.getParameter("tenureMonths"));
                if(rate.compareTo(BigDecimal.ZERO)<0||rate.compareTo(new BigDecimal("50"))>0||months<1||months>360)
                    throw new IllegalArgumentException();
            }catch(Exception e){res.sendError(400,"Enter an interest rate from 0 to 50 and a tenure from 1 to 360 months.");return;}
        }

        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                String email; BigDecimal principal;
                try(PreparedStatement p=c.prepareStatement("SELECT customer_email,loan_amount,status FROM loan WHERE loan_id=? FOR UPDATE")){
                    p.setLong(1,loanId);try(ResultSet r=p.executeQuery()){
                        if(!r.next())throw new SQLException("Loan application not found.");
                        if(!"Pending".equalsIgnoreCase(r.getString("status")))throw new SQLException("This loan has already been processed.");
                        email=r.getString("customer_email");principal=r.getBigDecimal("loan_amount");
                    }
                }
                if("Approved".equals(decision)){
                    emi=calculateEmi(principal,rate,months);
                    if(emi.signum()<=0)throw new SQLException("Could not calculate EMI.");
                    try(PreparedStatement p=c.prepareStatement("UPDATE customer SET deposit=deposit+? WHERE email=?")){
                        p.setBigDecimal(1,principal);p.setString(2,email);if(p.executeUpdate()!=1)throw new SQLException("Customer account not found.");
                    }
                    BigDecimal balance;
                    try(PreparedStatement p=c.prepareStatement("SELECT deposit FROM customer WHERE email=?")){
                        p.setString(1,email);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Customer balance unavailable.");balance=r.getBigDecimal(1);}
                    }
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO transactions(customer_email,transaction_type,amount,current_balance,performed_by) VALUES(?,'Loan Credit',?,?,?)")){
                        p.setString(1,email);p.setBigDecimal(2,principal);p.setBigDecimal(3,balance);p.setString(4,employeeId);p.executeUpdate();
                    }
                    try(PreparedStatement p=c.prepareStatement("UPDATE loan SET status='Approved',interest_rate=?,tenure_months=?,emi_amount=?,outstanding_balance=?,next_due_date=DATE_ADD(CURRENT_DATE,INTERVAL 1 MONTH),approved_at=CURRENT_TIMESTAMP WHERE loan_id=? AND status='Pending'")){
                        p.setBigDecimal(1,rate);p.setInt(2,months);p.setBigDecimal(3,emi);p.setBigDecimal(4,principal);p.setLong(5,loanId);
                        if(p.executeUpdate()!=1)throw new SQLException("Loan approval could not be saved.");
                    }
                }else{
                    try(PreparedStatement p=c.prepareStatement("UPDATE loan SET status='Rejected' WHERE loan_id=? AND status='Pending'")){
                        p.setLong(1,loanId);if(p.executeUpdate()!=1)throw new SQLException("Loan rejection could not be saved.");
                    }
                }
                c.commit();res.sendRedirect("LoanApprovalServlet");
            }catch(Exception e){try{c.rollback();}catch(SQLException x){e.addSuppressed(x);}throw e;}
            finally{try{c.setAutoCommit(true);}catch(SQLException ignored){}}
        }catch(Exception e){throw new ServletException("Loan decision failed. No changes were committed.",e);}
    }

    static BigDecimal calculateEmi(BigDecimal principal,BigDecimal annualRate,int months){
        BigDecimal monthly=annualRate.divide(new BigDecimal("1200"),12,RoundingMode.HALF_UP);
        if(monthly.signum()==0)return principal.divide(BigDecimal.valueOf(months),2,RoundingMode.HALF_UP);
        double r=monthly.doubleValue();
        double factor=Math.pow(1+r,months);
        return principal.multiply(BigDecimal.valueOf(r*factor/(factor-1))).setScale(2,RoundingMode.HALF_UP);
    }
    private static String esc(String s){if(s==null)return "";return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
}