package com.bank.servlet;

import java.io.IOException;
import java.math.BigDecimal;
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

@WebServlet("/AccountServlet")
public class AccountServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response)throws ServletException,IOException {
        response.sendRedirect("account.html");
    }
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response)throws ServletException,IOException {
        request.setCharacterEncoding("UTF-8"); response.setContentType("text/html;charset=UTF-8");
        String empId=(String)request.getSession().getAttribute("employeeId");
        if(empId==null||!"EMPLOYEE".equals(request.getSession().getAttribute("role"))){response.sendError(403);return;}
        String name=request.getParameter("name"),mobile=request.getParameter("mobile"),aadhar=request.getParameter("aadhar"),
            email=request.getParameter("email"),password=request.getParameter("password"),address=request.getParameter("address"),
            accountType=request.getParameter("accountType");
        BigDecimal initial;
        try{
            initial=new BigDecimal(request.getParameter("deposit"));
            if(initial.signum()<0||initial.scale()>2||name==null||name.isBlank()||mobile==null||aadhar==null||
                email==null||password==null||password.length()<8||address==null||
                !("Savings".equals(accountType)||"Current".equals(accountType)))throw new IllegalArgumentException();
        }catch(Exception ex){response.sendError(400,"Check the customer details, password and initial deposit.");return;}

        try(Connection con=DBConnection.getConnection()){
            con.setAutoCommit(false);
            try{
                long accountNo;
                String insert="INSERT INTO customer(name,mobile,aadhar,email,password,address,account_type,deposit,created_by) VALUES(?,?,?,?,?,?,?,?,?)";
                try(PreparedStatement ps=con.prepareStatement(insert,java.sql.Statement.RETURN_GENERATED_KEYS)){
                    ps.setString(1,name.trim());ps.setString(2,mobile.trim());ps.setString(3,aadhar.trim());
                    ps.setString(4,email.trim().toLowerCase());ps.setString(5,PasswordUtil.hash(password));
                    ps.setString(6,address.trim());ps.setString(7,accountType);ps.setBigDecimal(8,initial);ps.setString(9,empId);
                    ps.executeUpdate();try(ResultSet keys=ps.getGeneratedKeys()){if(!keys.next())throw new IllegalStateException("Account number was not generated.");accountNo=keys.getLong(1);}
                }
                if(initial.signum()>0){
                    try(PreparedStatement tx=con.prepareStatement("INSERT INTO transactions(customer_email,transaction_type,amount,current_balance,performed_by) VALUES(?,?,?,?,?)")){
                        tx.setString(1,email.trim().toLowerCase());tx.setString(2,"Opening Deposit");tx.setBigDecimal(3,initial);tx.setBigDecimal(4,initial);tx.setString(5,empId);tx.executeUpdate();
                    }
                }
                con.commit();
                response.getWriter().println("<!doctype html><html><head><meta charset='UTF-8'><link rel='stylesheet' href='css/style.css'></head><body><main class='container'><h1>Account created</h1><p>Customer account number: <strong>"+accountNo+"</strong></p><p>Give this account number to the customer securely.</p><a href='employee-dashboard.html'>Back to employee dashboard</a></main></body></html>");
            }catch(Exception ex){try{con.rollback();}catch(Exception ignored){}throw ex;}
        }catch(java.sql.SQLIntegrityConstraintViolationException ex){response.sendError(409,"Mobile, Aadhaar or email is already registered.");}
        catch(Exception ex){throw new ServletException("Could not create customer account.",ex);}
    }
}
