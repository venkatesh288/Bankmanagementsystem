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

@WebServlet("/ProfileServlet")
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try {

            // Check Login Session
            String email = (String) request.getSession().getAttribute("email");

            if (email == null) {
                response.sendRedirect("login.html");
                return;
            }

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM customer WHERE email=?");
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            response.getWriter().println("<html>");
            response.getWriter().println("<head>");
            response.getWriter().println("<title>Customer Profile</title>");
            response.getWriter().println("<link rel='stylesheet' href='css/style.css'>");
            response.getWriter().println("</head>");
            response.getWriter().println("<body>");

            // Navbar
            response.getWriter().println(
                    "<div class='navbar'>"
                    + "<div class='bankname'>ABC BANK</div>"
                    + "<div class='navmenu'>"
                    + "<a href='dashboard.html'>Dashboard</a>"
                    + "<a href='LogoutServlet'>Logout</a>"
                    + "</div>"
                    + "</div>");

            response.getWriter().println("<div class='container'>");

            response.getWriter().println("<h1>Customer Profile</h1>");

            if (rs.next()) {

                response.getWriter().println("<table>");

                response.getWriter().println("<tr><th>Field</th><th>Details</th></tr>");

                response.getWriter().println("<tr><td>Name</td><td>"
                        + rs.getString("name") + "</td></tr>");

                response.getWriter().println("<tr><td>Mobile Number</td><td>"
                        + rs.getString("mobile") + "</td></tr>");

                response.getWriter().println("<tr><td>Aadhaar Number</td><td>"
                        + rs.getString("aadhar") + "</td></tr>");

                response.getWriter().println("<tr><td>Email</td><td>"
                        + rs.getString("email") + "</td></tr>");

                response.getWriter().println("<tr><td>Address</td><td>"
                        + rs.getString("address") + "</td></tr>");

                response.getWriter().println("<tr><td>Account Type</td><td>"
                        + rs.getString("account_type") + "</td></tr>");

                response.getWriter().println("<tr><td>Current Balance</td><td>&#8377;"
                        + rs.getDouble("deposit") + "</td></tr>");

            } else {

                response.getWriter().println("<h2>No Customer Record Found</h2>");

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
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        doGet(request, response);
    }
}