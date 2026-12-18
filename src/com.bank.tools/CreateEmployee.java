package com.bank.tools;

import java.sql.Connection;
import java.sql.PreparedStatement;
import com.bank.db.DBConnection;
import com.bank.util.PasswordUtil;

/**
 * One-time employee bootstrap utility.
 * Run from a trusted administrator workstation with DB_URL, DB_USER
 * (or DB_USERNAME), and DB_PASSWORD configured:
 * java com.bank.tools.CreateEmployee EMP001 "Branch Manager" "Tadepalligudem" "StrongPassword"
 * Never commit a real employee password or its hash to the repository.
 */
public final class CreateEmployee {
    private CreateEmployee() {}
    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            System.err.println("Usage: CreateEmployee <employeeId> <name> <branch> <password>");
            System.exit(2);
        }
        String sql="INSERT INTO employees(emp_id,name,password_hash,branch) VALUES(?,?,?,?)";
        try (Connection con=DBConnection.getConnection(); PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,args[0]);
            ps.setString(2,args[1]);
            ps.setString(3,PasswordUtil.hash(args[3]));
            ps.setString(4,args[2]);
            ps.executeUpdate();
            System.out.println("Employee account created: "+args[0]);
        }
    }
}
