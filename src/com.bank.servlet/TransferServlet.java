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

@WebServlet("/TransferServlet")
public class TransferServlet extends HttpServlet {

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
        response.getWriter().println(
"<div class='navbar'>"
+ "<div class='bankname'>ABC BANK</div>"
+ "<div class='navmenu'>"
+ "<a href='ProfileServlet'>Profile</a>"
+ "<a href='dashboard.html'>Dashboard</a>"
+ "<a href='index.html'>Logout</a>"
+ "</div>"
+ "</div>");
        response.getWriter().println("<div class='container'>");

        try {

            String senderEmail =
                    (String) request.getSession().getAttribute("email");

            if (senderEmail == null) {
                response.getWriter().println("<h2>Please Login First</h2>");
                response.getWriter().println("</div></body></html>");
                return;
            }

            String receiverMobile = request.getParameter("receiverMobile");
            double amount = Double.parseDouble(request.getParameter("amount"));

            Connection con = DBConnection.getConnection();

            // Sender Balance
            PreparedStatement ps1 =
                    con.prepareStatement("SELECT deposit FROM customer WHERE email=?");
            ps1.setString(1, senderEmail);

            ResultSet rs = ps1.executeQuery();

            if (!rs.next()) {
                response.getWriter().println("<h2>Sender Account Not Found</h2>");
                response.getWriter().println("</div></body></html>");
                return;
            }

            double senderBalance = rs.getDouble("deposit");

            if (senderBalance < amount) {
                response.getWriter().println("<h2 style='color:red;'>Insufficient Balance</h2>");
                response.getWriter().println("<a href='transfer.html'><button>Back</button></a>");
                response.getWriter().println("</div></body></html>");
                return;
            }

            // Check Receiver Mobile
            PreparedStatement ps2 =
                    con.prepareStatement("SELECT email,deposit FROM customer WHERE mobile=?");
            ps2.setString(1, receiverMobile);

            ResultSet rs2 = ps2.executeQuery();

            if (!rs2.next()) {

                response.getWriter().println("<h2 style='color:red;'>Receiver Mobile Number does not exist!</h2>");
                response.getWriter().println("<br>");
                response.getWriter().println("<a href='transfer.html'><button>Try Again</button></a>");
                response.getWriter().println("</div></body></html>");

                rs.close();
                rs2.close();
                ps1.close();
                ps2.close();
                con.close();
                return;
            }

            String receiverEmail = rs2.getString("email");
            double receiverBalance = rs2.getDouble("deposit");

            double newSenderBalance = senderBalance - amount;
            double newReceiverBalance = receiverBalance + amount;

            // Debit Sender
            PreparedStatement ps3 =
                    con.prepareStatement("UPDATE customer SET deposit=? WHERE email=?");
            ps3.setDouble(1, newSenderBalance);
            ps3.setString(2, senderEmail);
            ps3.executeUpdate();

            // Credit Receiver
            PreparedStatement ps4 =
                    con.prepareStatement("UPDATE customer SET deposit=? WHERE email=?");
            ps4.setDouble(1, newReceiverBalance);
            ps4.setString(2, receiverEmail);
            ps4.executeUpdate();

            // Sender Transaction
            PreparedStatement ps5 =
                    con.prepareStatement(
                    "INSERT INTO transactions(customer_email,transaction_type,amount,current_balance) VALUES(?,?,?,?)");

            ps5.setString(1, senderEmail);
            ps5.setString(2, "Transfer");
            ps5.setDouble(3, amount);
            ps5.setDouble(4, newSenderBalance);
            ps5.executeUpdate();

            // Receiver Transaction
            PreparedStatement ps6 =
                    con.prepareStatement(
                    "INSERT INTO transactions(customer_email,transaction_type,amount,current_balance) VALUES(?,?,?,?)");

            ps6.setString(1, receiverEmail);
            ps6.setString(2, "Received");
            ps6.setDouble(3, amount);
            ps6.setDouble(4, newReceiverBalance);
            ps6.executeUpdate();

            response.getWriter().println("<h2 style='color:green;'>Transfer Successful</h2>");
            response.getWriter().println("<h3>Transferred Amount : &#8377;" + amount + "</h3>");
            response.getWriter().println("<h3>Your Current Balance : &#8377;" + newSenderBalance + "</h3>");
            response.getWriter().println("<br>");
            response.getWriter().println("<a href='dashboard.html'><button>Back to Dashboard</button></a>");

            rs.close();
            rs2.close();
            ps1.close();
            ps2.close();
            ps3.close();
            ps4.close();
            ps5.close();
            ps6.close();
            con.close();

        } catch (Exception e) {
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