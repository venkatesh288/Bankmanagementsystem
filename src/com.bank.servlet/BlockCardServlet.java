package com.bank.servlet;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/BlockCardServlet")
public class BlockCardServlet extends HttpServlet {
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
  if(!"CUSTOMER".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
  Long id=(Long)req.getSession().getAttribute("customerId");
  try(Connection c=com.bank.db.DBConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE customer SET card_status='BLOCKED' WHERE customer_id=?")){
   p.setLong(1,id);p.executeUpdate();res.sendRedirect("ProfileServlet?card=blocked");
  }catch(Exception e){throw new ServletException("Unable to block card.",e);}
 }
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws IOException{res.sendError(405);}
}
