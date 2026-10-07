package com.bank.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.bank.db.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {


    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {


        response.setContentType("text/html");


        String username = request.getParameter("username");
        String password = request.getParameter("password");


        try {


            Connection con = DBConnection.getConnection();


            String sql =
            "SELECT * FROM customer WHERE (email=? OR mobile=?) AND password=?";


            PreparedStatement ps =
            con.prepareStatement(sql);


            ps.setString(1, username);
            ps.setString(2, username);
            ps.setString(3, password);


            ResultSet rs = ps.executeQuery();



            if(rs.next()) {


                // Store logged in customer email
                request.getSession().setAttribute(
                        "email",
                        rs.getString("email")
                );


                response.sendRedirect("dashboard.html");


            }
            else {


                response.getWriter().println(
                "<h2 style='color:red;'>Invalid Username or Password</h2>"
                );


                response.getWriter().println(
                "<a href='login.html'>Try Again</a>"
                );


            }


            rs.close();
            ps.close();
            con.close();



        }
        catch(Exception e)
        {

            e.printStackTrace(response.getWriter());

        }


    }

}