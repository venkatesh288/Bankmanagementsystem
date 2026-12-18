package com.bank.servlet;
import java.io.IOException;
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

@WebServlet("/ChangePasswordServlet")
public class ChangePasswordServlet extends HttpServlet {
 @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
  if(!"CUSTOMER".equals(req.getSession().getAttribute("role"))){res.sendError(403);return;}
  String current=req.getParameter("currentPassword"),next=req.getParameter("newPassword");
  if(current==null||next==null||next.length()<8){res.sendError(400,"New password must contain at least 8 characters.");return;}
  long id=(Long)req.getSession().getAttribute("customerId");
  try(Connection c=DBConnection.getConnection();PreparedStatement q=c.prepareStatement("SELECT password FROM customer WHERE customer_id=?")){
   q.setLong(1,id);try(ResultSet r=q.executeQuery()){
    if(!r.next()||!PasswordUtil.verify(current,r.getString(1))){res.sendError(400,"Current password is incorrect.");return;}
    try(PreparedStatement u=c.prepareStatement("UPDATE customer SET password=? WHERE customer_id=?")){
     u.setString(1,PasswordUtil.hash(next));u.setLong(2,id);u.executeUpdate();
    }
   }
   res.sendRedirect("security.html?updated=1");
  }catch(Exception e){throw new ServletException("Unable to change password.",e);}
 }
}
