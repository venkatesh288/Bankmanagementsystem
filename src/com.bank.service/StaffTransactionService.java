package com.bank.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.bank.db.DBConnection;

/** Atomic staff cash deposit/withdrawal and matching audit transaction. */
public final class StaffTransactionService {
    private StaffTransactionService() {}

    public static BigDecimal perform(String employeeId, long accountNo, BigDecimal amount, boolean deposit)
            throws Exception {
        if (employeeId == null || accountNo <= 0 || amount == null || amount.signum() <= 0 || amount.scale() > 2)
            throw new IllegalArgumentException("Enter a valid account number and positive amount (maximum 2 decimals).");
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                BigDecimal balance;
                String email;
                try (PreparedStatement lock = con.prepareStatement(
                        "SELECT email,deposit FROM customer WHERE customer_id=? FOR UPDATE")) {
                    lock.setLong(1, accountNo);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Customer account not found.");
                        email = rs.getString("email");
                        balance = rs.getBigDecimal("deposit");
                    }
                }
                BigDecimal newBalance = deposit ? balance.add(amount) : balance.subtract(amount);
                if (newBalance.signum() < 0) throw new IllegalArgumentException("Insufficient customer balance.");
                try (PreparedStatement update = con.prepareStatement(
                        "UPDATE customer SET deposit=? WHERE customer_id=?")) {
                    update.setBigDecimal(1,newBalance); update.setLong(2,accountNo);
                    if (update.executeUpdate()!=1) throw new IllegalStateException("Balance update failed.");
                }
                try (PreparedStatement audit = con.prepareStatement(
                        "INSERT INTO transactions(customer_email,transaction_type,amount,current_balance,performed_by) VALUES(?,?,?,?,?)")) {
                    audit.setString(1,email); audit.setString(2,deposit?"Deposit":"Withdraw");
                    audit.setBigDecimal(3,amount); audit.setBigDecimal(4,newBalance); audit.setString(5,employeeId);
                    audit.executeUpdate();
                }
                con.commit();
                return newBalance;
            } catch (Exception ex) {
                try { con.rollback(); } catch (Exception ignored) { }
                throw ex;
            } finally {
                try { con.setAutoCommit(true); } catch (Exception ignored) { }
            }
        }
    }
}
