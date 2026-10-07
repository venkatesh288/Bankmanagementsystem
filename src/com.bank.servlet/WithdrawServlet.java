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

@WebServlet("/WithdrawServlet")
public class WithdrawServlet extends HttpServlet {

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

        // Navigation Bar
        response.getWriter().println(
            "<div class='navbar'>"
          + "<div class='bankname'><h2>ABC BANK</h2></div>"
          + "<div class='navmenu'>"
          + "<a href='ProfileServlet'>Profile</a>"
          + "<a href='dashboard.html'>Dashboard</a>"
          + "<a href='index.html'>Logout</a>"
          + "</div>"
          + "</div>"
        );

        response.getWriter().println("<div class='container'>");

        try {

            String email = (String) request.getSession().getAttribute("email");

            if (email == null) {
                response.getWriter().println("<h2>Please Login First</h2>");
                response.getWriter().println("<a href='login.html'><button>Login</button></a>");
                response.getWriter().println("</div></body></html>");
                return;
            }

            double amount = Double.parseDouble(request.getParameter("amount"));

            Connection con = DBConnection.getConnection();

            // Get Current Balance
            PreparedStatement check = con.prepareStatement(
                    "SELECT deposit FROM customer WHERE email=?");
            check.setString(1, email);

            ResultSet rs = check.executeQuery();

            if (rs.next()) {

                double balance = rs.getDouble("deposit");

                if (balance >= amount) {

                    double newBalance = balance - amount;

                    // Update Balance
                    PreparedStatement ps1 = con.prepareStatement(
                            "UPDATE customer SET deposit=? WHERE email=?");

                    ps1.setDouble(1, newBalance);
                    ps1.setString(2, email);

                    int result = ps1.executeUpdate();

                    if (result > 0) {

                        // Save Transaction
                        PreparedStatement ps2 = con.prepareStatement(
                                "INSERT INTO transactions(customer_email,transaction_type,amount,current_balance) VALUES(?,?,?,?)");

                        ps2.setString(1, email);
                        ps2.setString(2, "Withdraw");
                        ps2.setDouble(3, amount);
                        ps2.setDouble(4, newBalance);

                        ps2.executeUpdate();

                        ps2.close();

                        response.getWriter().println("<h2 style='color:green;'>Withdrawal Successful</h2>");
                        response.getWriter().println("<h3>Amount Withdrawn : &#8377;" + amount + "</h3>");
                        response.getWriter().println("<h3>Current Balance : &#8377;" + newBalance + "</h3>");

                    } else {

                        response.getWriter().println("<h2 style='color:red;'>Withdrawal Failed</h2>");
                    }

                    ps1.close();

                } else {

                    response.getWriter().println("<h2 style='color:red;'>Insufficient Balance</h2>");
                }

            } else {

                response.getWriter().println("<h2 style='color:red;'>Account Not Found</h2>");
            }

            rs.close();
            check.close();
            con.close();

        } catch (Exception e) {

            e.printStackTrace(response.getWriter());

        }

        response.getWriter().println("<br><br>");
        response.getWriter().println("<a href='dashboard.html'><button>Back to Dashboard</button></a>");
        response.getWriter().println("</div>");
        response.getWriter().println("</body>");
        response.getWriter().println("</html>");
    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        doPost(request, response);
    }
}