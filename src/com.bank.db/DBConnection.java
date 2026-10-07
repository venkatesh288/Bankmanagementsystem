package com.bank.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBConnection {

    public static Connection getConnection() {

        Connection con = null;

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bankdb",
                "root",
                ""
            );

            System.out.println("Connected Successfully!");

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT DATABASE()");

            if (rs.next()) {
                System.out.println("Current Database = " + rs.getString(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return con;
    }
}