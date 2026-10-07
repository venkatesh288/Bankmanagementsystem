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

@WebServlet("/TransactionServlet")
public class TransactionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");

        try {

            String email = (String) request.getSession().getAttribute("email");

            if (email == null) {
                response.sendRedirect("login.html");
                return;
            }

            Connection con = DBConnection.getConnection();

            String sql = "SELECT * FROM transactions WHERE customer_email=? ORDER BY transaction_date DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            response.getWriter().println("<html>");
            response.getWriter().println("<head>");
            response.getWriter().println("<title>Transaction History</title>");
            response.getWriter().println("<link rel='stylesheet' href='css/style.css?v=5'>");
            response.getWriter().println("</head>");
            response.getWriter().println("<body>");

            // Navigation Bar
            response.getWriter().println(
                    "<div class='navbar'>"
                    + "<div class='bankname'>ABC BANK</div>"
                    + "<div class='navmenu'>"
                    + "<a href='ProfileServlet'>Profile</a>"
                    + "<a href='dashboard.html'>Dashboard</a>"
                    + "<a href='index.html'>Logout</a>"
                    + "</div>"
                    + "</div>");
            response.getWriter().println("<div class='venky'>");


            response.getWriter().println("<h1>Transaction History</h1>");

            response.getWriter().println("<table >");
            // border='1' width='100%' cellpadding='10'
            response.getWriter().println("<tr>");
            response.getWriter().println("<th>ID</th>");
            response.getWriter().println("<th>Email</th>");
            response.getWriter().println("<th>Type</th>");
            response.getWriter().println("<th>Amount</th>");
            response.getWriter().println("<th>Balance</th>");
            response.getWriter().println("<th>Date</th>");
            response.getWriter().println("</tr>");

            boolean found = false;

            while (rs.next()) {

                found = true;

                response.getWriter().println("<tr>");
                response.getWriter().println("<td>" + rs.getInt("transaction_id") + "</td>");
                response.getWriter().println("<td>" + rs.getString("customer_email") + "</td>");
                response.getWriter().println("<td>" + rs.getString("transaction_type") + "</td>");
                response.getWriter().println("<td>&#8377;" + rs.getDouble("amount") + "</td>");
                response.getWriter().println("<td>&#8377;" + rs.getDouble("current_balance") + "</td>");
                response.getWriter().println("<td>" + rs.getTimestamp("transaction_date") + "</td>");
                response.getWriter().println("</tr>");
            }

            if (!found) {

                response.getWriter().println("<tr>");
                response.getWriter().println("<td colspan='6'>No Transactions Found</td>");
                response.getWriter().println("</tr>");

            }

            response.getWriter().println("</table>");

            response.getWriter().println("<br>");

            response.getWriter().println("<a href='dashboard.html'>");
            response.getWriter().println("<button>Back to Dashboard</button>");
            response.getWriter().println("</a>");

            response.getWriter().println("</div>");

            response.getWriter().println("</body>");
            response.getWriter().println("</html>");

            rs.close();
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

        doPost(request, response);

    }
}