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

@WebServlet("/AccountServlet")
public class AccountServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect("account.html");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");

        try {

            String name = request.getParameter("name");
            String mobile = request.getParameter("mobile");
            String aadhar = request.getParameter("aadhar");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String address = request.getParameter("address");
            String accountType = request.getParameter("accountType");
            double deposit = Double.parseDouble(request.getParameter("deposit"));

            Connection con = DBConnection.getConnection();

            if (con == null) {
                response.getWriter().println("<h2>Database Connection Failed!</h2>");
                return;
            }

            // Check duplicate mobile number
            String checkSql = "SELECT * FROM customer WHERE mobile=?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setString(1, mobile);

            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {

                response.getWriter().println("<html>");
                response.getWriter().println("<head>");
                response.getWriter().println("<title>ABC Bank</title>");
                response.getWriter().println("<link rel='stylesheet' href='css/style.css'>");
                response.getWriter().println("</head>");
                response.getWriter().println("<body>");

                response.getWriter().println("<div class='container'>");

                response.getWriter().println("<h2 style='color:red;'>Mobile Number Already Exists!</h2>");
                response.getWriter().println("<p>Please use another Mobile Number.</p>");
                response.getWriter().println("<br>");
                response.getWriter().println("<a href='account.html'><button>Back</button></a>");

                response.getWriter().println("</div>");
                response.getWriter().println("</body>");
                response.getWriter().println("</html>");

                rs.close();
                checkPs.close();
                con.close();
                return;
            }

            rs.close();
            checkPs.close();

            // Insert customer
            String sql = "INSERT INTO customer(name,mobile,aadhar,email,password,address,account_type,deposit) VALUES(?,?,?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, mobile);
            ps.setString(3, aadhar);
            ps.setString(4, email);
            ps.setString(5, password);
            ps.setString(6, address);
            ps.setString(7, accountType);
            ps.setDouble(8, deposit);

            int rows = ps.executeUpdate();

            ps.close();
            con.close();

            if (rows > 0) {

                response.getWriter().println("<html>");
                response.getWriter().println("<head>");
                response.getWriter().println("<title>ABC Bank</title>");
                response.getWriter().println("<link rel='stylesheet' href='css/style.css'>");

                // Redirect after 3 seconds
                response.getWriter().println("<meta http-equiv='refresh' content='3;URL=login.html'>");

                response.getWriter().println("</head>");
                response.getWriter().println("<body>");

                response.getWriter().println("<div class='container'>");

                response.getWriter().println("<h1>ABC BANK</h1>");

                response.getWriter().println("<h2 style='color:green;'>Account Created Successfully!</h2>");

                response.getWriter().println("<p>Your account has been created successfully.</p>");

                response.getWriter().println("<p>Redirecting to Login Page...</p>");

                response.getWriter().println("<br>");

                response.getWriter().println("<a href='login.html'>");
                response.getWriter().println("<button>Login Now</button>");
                response.getWriter().println("</a>");

                response.getWriter().println("</div>");

                response.getWriter().println("</body>");
                response.getWriter().println("</html>");

            } else {

                response.getWriter().println("<html>");
                response.getWriter().println("<head>");
                response.getWriter().println("<title>ABC Bank</title>");
                response.getWriter().println("<link rel='stylesheet' href='css/style.css'>");
                response.getWriter().println("</head>");
                response.getWriter().println("<body>");

                response.getWriter().println("<div class='container'>");

                response.getWriter().println("<h2 style='color:red;'>Account Creation Failed!</h2>");

                response.getWriter().println("<br>");

                response.getWriter().println("<a href='account.html'>");
                response.getWriter().println("<button>Back</button>");
                response.getWriter().println("</a>");

                response.getWriter().println("</div>");

                response.getWriter().println("</body>");
                response.getWriter().println("</html>");
            }

        } catch (Exception e) {
            e.printStackTrace(response.getWriter());
        }
    }
}