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

@WebServlet("/LoanRepaymentServlet")
public class LoanRepaymentServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        if(!"CUSTOMER".equals(req.getSession().getAttribute("role"))){res.sendRedirect("login.html");return;}
        String email=(String)req.getSession().getAttribute("email");
        res.setContentType("text/html;charset=UTF-8");var out=res.getWriter();
        out.println("<!doctype html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'><link rel='stylesheet' href='css/style.css?v=abc-premium-20261219'><title>My loans | ABC Bank</title></head><body>"
          +"<nav class='navbar'><div class='bankname'>ABC BANK</div><div class='navmenu'><a href='ProfileServlet'>Profile</a><a href='dashboard.html'>Dashboard</a><a href='LogoutServlet'>Logout</a></div></nav>"
          +"<main class='container'><p class='eyebrow'>BORROWING &amp; REPAYMENT</p><h1>My loans &amp; monthly EMI</h1><p>Track your approved loan, monthly instalment and repayment history.</p>");
        if("paid".equals(req.getParameter("result")))out.println("<div class='info-note'>Your EMI payment was recorded successfully.</div>");
        if("error".equals(req.getParameter("result")))out.println("<div class='info-note'>Payment could not be completed. Check your available account balance and due date.</div>");
        try(Connection c=DBConnection.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT loan_id,loan_type,loan_amount,status,interest_rate,tenure_months,emi_amount,outstanding_balance,next_due_date,created_at FROM loan WHERE customer_email=? ORDER BY created_at DESC")){
            p.setString(1,email);try(ResultSet r=p.executeQuery()){
                boolean found=false;
                while(r.next()){
                    found=true;long id=r.getLong("loan_id");String status=r.getString("status");
                    BigDecimal amount=r.getBigDecimal("loan_amount"),outstanding=r.getBigDecimal("outstanding_balance"),emi=r.getBigDecimal("emi_amount");
                    java.sql.Date due=r.getDate("next_due_date");
                    out.println("<section class='info-panel'><h2>"+esc(r.getString("loan_type"))+" · Loan #"+id+"</h2>"
                      +"<p><b>Application amount:</b> ₹"+amount+" &nbsp; <b>Status:</b> "+esc(status)+"</p>");
                    if("Approved".equalsIgnoreCase(status)||"Completed".equalsIgnoreCase(status)){
                        out.println("<div class='info-grid'>"
                          +"<div class='info-panel'><small>Annual interest</small><h2>"+r.getBigDecimal("interest_rate")+"%</h2></div>"
                          +"<div class='info-panel'><small>Repayment period</small><h2>"+r.getInt("tenure_months")+" months</h2></div>"
                          +"<div class='info-panel'><small>Monthly EMI</small><h2>₹"+emi+"</h2></div>"
                          +"<div class='info-panel'><small>Outstanding principal</small><h2>₹"+outstanding+"</h2></div></div>"
                          +"<p><b>Next EMI due:</b> "+(due==null?"No further payment":due.toString())+"</p>");
                        if("Approved".equalsIgnoreCase(status)&&due!=null){
                            out.println("<form method='post' action='LoanRepaymentServlet' onsubmit=\"return confirm('Pay the EMI now from your ABC Bank account?');\">"
                              +"<input type='hidden' name='loanId' value='"+id+"'><button type='submit'>Pay monthly EMI · ₹"+emi+"</button></form>");
                        }else if("Completed".equalsIgnoreCase(status)){out.println("<span class='staff-tag'>LOAN FULLY REPAID</span>");}
                        out.println("<h3>Repayment history</h3><div style='overflow-x:auto'><table><tr><th>EMI no.</th><th>Paid</th><th>Principal</th><th>Interest</th><th>Remaining</th><th>Payment date</th></tr>");
                        try(PreparedStatement hp=c.prepareStatement("SELECT emi_number,amount,principal_paid,interest_paid,remaining_balance,paid_at FROM loan_repayments WHERE loan_id=? ORDER BY emi_number")){
                            hp.setLong(1,id);try(ResultSet h=hp.executeQuery()){boolean any=false;while(h.next()){any=true;out.println("<tr><td>"+h.getInt("emi_number")+"</td><td>₹"+h.getBigDecimal("amount")+"</td><td>₹"+h.getBigDecimal("principal_paid")+"</td><td>₹"+h.getBigDecimal("interest_paid")+"</td><td>₹"+h.getBigDecimal("remaining_balance")+"</td><td>"+h.getTimestamp("paid_at")+"</td></tr>");}if(!any)out.println("<tr><td colspan='6'>No repayments recorded yet.</td></tr>");}
                        }out.println("</table></div>");
                    }else if("Pending".equalsIgnoreCase(status)){
                        out.println("<p>Your application is waiting for employee approval. EMI and repayment dates will appear after approval.</p>");
                    }else{out.println("<p>This loan application was not approved.</p>");}
                    out.println("</section>");
                }
                if(!found)out.println("<section class='info-panel'><h2>No loan applications yet</h2><p>Apply for a loan to see your repayment schedule here.</p><a class='info-button' href='loan.html'>Apply for a loan</a></section>");
            }
        }catch(Exception e){throw new ServletException("Could not load loan information.",e);}
        out.println("<p><a class='text-link' href='dashboard.html'>Back to dashboard</a></p></main></body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        if(!"CUSTOMER".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
        String email=(String)req.getSession().getAttribute("email");long id;
        try{id=Long.parseLong(req.getParameter("loanId"));}catch(Exception e){res.sendError(400,"Invalid loan.");return;}
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                BigDecimal principal,rate,emi;String status;java.sql.Date due;
                try(PreparedStatement p=c.prepareStatement("SELECT loan_amount,interest_rate,emi_amount,outstanding_balance,status,next_due_date FROM loan WHERE loan_id=? AND customer_email=? FOR UPDATE")){
                    p.setLong(1,id);p.setString(2,email);try(ResultSet r=p.executeQuery()){
                        if(!r.next())throw new SQLException("Loan not found.");
                        status=r.getString("status");if(!"Approved".equalsIgnoreCase(status))throw new SQLException("This loan is not open for repayment.");
                        principal=r.getBigDecimal("outstanding_balance");rate=r.getBigDecimal("interest_rate");emi=r.getBigDecimal("emi_amount");due=r.getDate("next_due_date");
                    }
                }
                if(due==null)throw new SQLException("No payment is currently due.");
                try(PreparedStatement p=c.prepareStatement("SELECT CASE WHEN ? <= CURRENT_DATE THEN 1 ELSE 0 END")){
                    p.setDate(1,due);try(ResultSet r=p.executeQuery()){r.next();if(r.getInt(1)!=1)throw new SQLException("Your next EMI is not due yet.");}
                }
                BigDecimal interest=principal.multiply(rate).divide(new BigDecimal("1200"),2,RoundingMode.HALF_UP);
                BigDecimal totalDue=principal.add(interest).setScale(2,RoundingMode.HALF_UP);
                BigDecimal payment=emi.min(totalDue).setScale(2,RoundingMode.HALF_UP);
                BigDecimal principalPaid=payment.subtract(interest).max(BigDecimal.ZERO).min(principal).setScale(2,RoundingMode.HALF_UP);
                if(principalPaid.signum()<=0)throw new SQLException("EMI does not reduce principal. Contact the bank.");
                BigDecimal remaining=principal.subtract(principalPaid).setScale(2,RoundingMode.HALF_UP);
                BigDecimal newBalance;
                try(PreparedStatement p=c.prepareStatement("UPDATE customer SET deposit=deposit-? WHERE email=? AND deposit>=?")){
                    p.setBigDecimal(1,payment);p.setString(2,email);p.setBigDecimal(3,payment);
                    if(p.executeUpdate()!=1)throw new SQLException("Insufficient available account balance for this EMI.");
                }
                try(PreparedStatement p=c.prepareStatement("SELECT deposit FROM customer WHERE email=?")){
                    p.setString(1,email);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Customer account not found.");newBalance=r.getBigDecimal(1);}
                }
                int emiNumber;
                try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(MAX(emi_number),0)+1 FROM loan_repayments WHERE loan_id=?")){
                    p.setLong(1,id);try(ResultSet r=p.executeQuery()){r.next();emiNumber=r.getInt(1);}
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO loan_repayments(loan_id,customer_email,emi_number,amount,principal_paid,interest_paid,remaining_balance,due_date) VALUES(?,?,?,?,?,?,?,?)")){
                    p.setLong(1,id);p.setString(2,email);p.setInt(3,emiNumber);p.setBigDecimal(4,payment);p.setBigDecimal(5,principalPaid);p.setBigDecimal(6,payment.subtract(principalPaid));p.setBigDecimal(7,remaining);p.setDate(8,due);p.executeUpdate();
                }
                try(PreparedStatement p=c.prepareStatement("INSERT INTO transactions(customer_email,transaction_type,amount,current_balance) VALUES(?,'Loan Repayment',?,?)")){
                    p.setString(1,email);p.setBigDecimal(2,payment);p.setBigDecimal(3,newBalance);p.executeUpdate();
                }
                if(remaining.signum()==0){
                    try(PreparedStatement p=c.prepareStatement("UPDATE loan SET outstanding_balance=0,status='Completed',next_due_date=NULL WHERE loan_id=? AND customer_email=?")){
                        p.setLong(1,id);p.setString(2,email);p.executeUpdate();
                    }
                }else{
                    try(PreparedStatement p=c.prepareStatement("UPDATE loan SET outstanding_balance=?,next_due_date=DATE_ADD(next_due_date,INTERVAL 1 MONTH) WHERE loan_id=? AND customer_email=?")){
                        p.setBigDecimal(1,remaining);p.setLong(2,id);p.setString(3,email);p.executeUpdate();
                    }
                }
                c.commit();res.sendRedirect("LoanRepaymentServlet?result=paid");
            }catch(Exception e){try{c.rollback();}catch(SQLException x){e.addSuppressed(x);}res.sendRedirect("LoanRepaymentServlet?result=error");}
            finally{try{c.setAutoCommit(true);}catch(SQLException ignored){}}
        }catch(SQLException e){throw new ServletException("Could not process loan repayment.",e);}
    }
    private static String esc(String s){if(s==null)return "";return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
}