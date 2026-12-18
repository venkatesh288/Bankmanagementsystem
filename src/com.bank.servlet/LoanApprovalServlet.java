package com.bank.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import com.bank.db.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/LoanApprovalServlet")
public class LoanApprovalServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException {
        if(!"EMPLOYEE".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
        res.setContentType("text/html;charset=UTF-8");
        res.getWriter().println("<!doctype html><html><head><meta charset='UTF-8'><link rel='stylesheet' href='css/style.css'><title>Loan approvals</title></head><body><main class='container dashboard-card'><h1>Pending loan applications</h1><table><tr><th>Loan ID</th><th>Customer email</th><th>Type</th><th>Amount</th><th>Applied</th><th>Decision</th></tr>");
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT loan_id,customer_email,loan_type,loan_amount,created_at FROM loan WHERE status='Pending' ORDER BY created_at")){
            try(java.sql.ResultSet r=p.executeQuery()){while(r.next()){
                long id=r.getLong("loan_id");
                res.getWriter().println("<tr><td>"+id+"</td><td>"+escape(r.getString("customer_email"))+"</td><td>"+escape(r.getString("loan_type"))+"</td><td>₹"+r.getBigDecimal("loan_amount")+"</td><td>"+r.getTimestamp("created_at")+"</td><td><form method='post' action='LoanApprovalServlet'><input type='hidden' name='loanId' value='"+id+"'><button name='decision' value='Approved'>Approve</button><button name='decision' value='Rejected'>Reject</button></form></td></tr>");
            }}
        }catch(Exception e){throw new ServletException("Could not load loan applications.",e);}
        res.getWriter().println("</table><p><a href='employee-dashboard.html'>Back to dashboard</a></p></main></body></html>");
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException {
        if(!"EMPLOYEE".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
        String decision=req.getParameter("decision");long loanId;
        try{loanId=Long.parseLong(req.getParameter("loanId"));}catch(Exception e){res.sendError(400,"Invalid loan ID.");return;}
        if(!"Approved".equals(decision)&&!"Rejected".equals(decision)){res.sendError(400,"Invalid decision.");return;}
        try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE loan SET status=? WHERE loan_id=? AND status='Pending'")){
            p.setString(1,decision);p.setLong(2,loanId);
            if(p.executeUpdate()!=1){res.sendError(409,"Loan is no longer pending.");return;}
            res.sendRedirect("LoanApprovalServlet");
        }catch(Exception e){throw new ServletException("Could not update loan decision.",e);}
    }
    private static String escape(String s){if(s==null)return "";return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");}
}
