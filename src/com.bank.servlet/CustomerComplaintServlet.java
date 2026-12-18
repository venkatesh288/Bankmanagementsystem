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

@WebServlet("/CustomerComplaintServlet")
public class CustomerComplaintServlet extends HttpServlet {
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
  if(!"CUSTOMER".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
  String subject=req.getParameter("subject"),message=req.getParameter("message");
  if(subject==null||subject.isBlank()||message==null||message.isBlank()||subject.length()>160||message.length()>5000){res.sendError(400,"Please enter a subject and message.");return;}
  long id=(Long)req.getSession().getAttribute("customerId");
  try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO customer_complaints(customer_id,subject,message) VALUES(?,?,?)")){
   p.setLong(1,id);p.setString(2,subject.trim());p.setString(3,message.trim());p.executeUpdate();res.sendRedirect("customer-service.html?submitted=1");
  }catch(Exception e){throw new ServletException("Unable to submit customer complaint.",e);}
 }
}
