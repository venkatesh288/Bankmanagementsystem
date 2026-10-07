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

@WebServlet("/DepositServlet")
public class DepositServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");

        response.getWriter().println("<html>");
        response.getWriter().println("<head>");
        response.getWriter().println("<title>Deposit</title>");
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
                + "</div>");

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

            // Update Balance
            String updateSql = "UPDATE customer SET deposit = deposit + ? WHERE email=?";
            PreparedStatement ps1 = con.prepareStatement(updateSql);
            ps1.setDouble(1, amount);
            ps1.setString(2, email);

            int result = ps1.executeUpdate();

            if (result > 0) {

                // Get Updated Balance
                String balanceSql = "SELECT deposit FROM customer WHERE email=?";
                PreparedStatement ps2 = con.prepareStatement(balanceSql);
                ps2.setString(1, email);

                ResultSet rs = ps2.executeQuery();

                double balance = 0;

                if (rs.next()) {
                    balance = rs.getDouble("deposit");
                }

                rs.close();
                ps2.close();

                // Save Transaction
                String transactionSql =
                        "INSERT INTO transactions(customer_email, transaction_type, amount, current_balance) VALUES(?,?,?,?)";

                PreparedStatement ps3 = con.prepareStatement(transactionSql);

                ps3.setString(1, email);
                ps3.setString(2, "Deposit");
                ps3.setDouble(3, amount);
                ps3.setDouble(4, balance);

                ps3.executeUpdate();
                ps3.close();

                response.getWriter().println("<h2 style='color:green;'>Deposit Successful</h2>");
                response.getWriter().println("<h3>Deposited Amount : &#8377;" + amount + "</h3>");
                response.getWriter().println("<h3>Current Balance : &#8377;" + balance + "</h3>");
                response.getWriter().println("<br>");
                response.getWriter().println("<a href='dashboard.html'><button>Back to Dashboard</button></a>");

            } else {

                response.getWriter().println("<h2 style='color:red;'>Deposit Failed!</h2>");

            }

            ps1.close();
            con.close();

        } catch (Exception e) {

            response.getWriter().println("<h2 style='color:red;'>Error Occurred!</h2>");
            e.printStackTrace(response.getWriter());

        }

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