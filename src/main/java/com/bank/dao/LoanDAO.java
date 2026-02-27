package com.bank.dao;

import com.onlinebank.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

public class LoanDAO {

    public void saveLoan(String email, String loanType, double amount) {
        String createTableSql =
                "CREATE TABLE IF NOT EXISTS loans (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "email VARCHAR(120) NOT NULL, " +
                        "loan_type VARCHAR(80) NOT NULL, " +
                        "amount DOUBLE NOT NULL, " +
                        "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                        ")";
        String insertSql = "INSERT INTO loans(email, loan_type, amount) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             PreparedStatement ps = con.prepareStatement(insertSql)) {

            st.executeUpdate(createTableSql);

            ps.setString(1, email);
            ps.setString(2, loanType);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Failed to save loan: " + e.getMessage(), e);
        }
    }
}
