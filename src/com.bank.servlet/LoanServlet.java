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

@WebServlet("/LoanServlet")
public class LoanServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().println("<html>");
response.getWriter().println("<head>");
response.getWriter().println("<title>ABC Bank</title>");
response.getWriter().println("<link rel='stylesheet' href='css/style.css'>");
response.getWriter().println("</head>");
response.getWriter().println("<body>");
response.getWriter().println("<div class='container'>");

        try {

            // Logged-in email
            String email = (String) request.getSession().getAttribute("email");

            if (email == null) {
                response.getWriter().println("<h2>Please Login First.</h2>");
                return;
            }

            String loanType = request.getParameter("loanType");
            double amount = Double.parseDouble(request.getParameter("amount"));

            Connection con = DBConnection.getConnection();

            // Get mobile number from customer table
            String mobile = "";

            String query = "SELECT mobile FROM customer WHERE email=?";

            PreparedStatement ps1 = con.prepareStatement(query);
            ps1.setString(1, email);

            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                mobile = rs.getString("mobile");
            }

            rs.close();
            ps1.close();

            // Insert loan
            String sql = "INSERT INTO loan(customer_email, mobile, loan_type, loan_amount, status) VALUES(?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, mobile);
            ps.setString(3, loanType);
            ps.setDouble(4, amount);
            ps.setString(5, "Pending");

            int result = ps.executeUpdate();

            if (result > 0) {

                response.getWriter().println("<h2 style='color:green;'>Loan Application Submitted Successfully</h2>");
                response.getWriter().println("<p>Email : " + email + "</p>");
                response.getWriter().println("<p>Mobile : " + mobile + "</p>");
                response.getWriter().println("<p>Loan Type : " + loanType + "</p>");
                response.getWriter().println("<p>Loan Amount : &#8377;" + amount + "</p>");
                response.getWriter().println("<p>Status : Pending</p>");
                response.getWriter().println("<br>");
                //response.getWriter().println("<a href='dashboard.html'>Back to Dashboard</a>");
                 response.getWriter().println("<br>");
response.getWriter().println("<a href='dashboard.html'><button>Back to Dashboard</button></a>");
response.getWriter().println("</div>");
response.getWriter().println("<body>");
response.getWriter().println(
"<div class='navbar'>"
+ "<div class='bankname'>ABC BANK</div>"
+ "<div class='navmenu'>"
+ "<a href='ProfileServlet'>Profile</a>"
+ "<a href='dashboard.html'>Dashboard</a>"
+ "<a href='index.html'>Logout</a>"
+ "</div>"
+ "</div>");
response.getWriter().println("</html>");

            } else {

                response.getWriter().println("<h2>Loan Application Failed.</h2>");

            }

            ps.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace(response.getWriter());

        }

    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect("loan.html");

    }
}