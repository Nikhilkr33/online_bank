package com.onlinebank.dao;

import com.onlinebank.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class LoanRequestDao {

    private String lastError;

    public String getLastError() {
        return lastError;
    }

    public boolean saveLoanRequest(int userId, String loanType, double amount, int tenureMonths, String purpose) {
        lastError = null;
        String sql = "INSERT INTO loan_requests (user_id, loan_type, amount, tenure_months, purpose, status, created_at) VALUES (?, ?, ?, ?, ?, 'PENDING', ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, loanType);
            ps.setDouble(3, amount);
            ps.setInt(4, tenureMonths);
            ps.setString(5, purpose);
            ps.setTimestamp(6, new Timestamp(System.currentTimeMillis()));

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }

    public List<LoanRequestView> getAllLoanRequests() {
        lastError = null;
        String sql = "SELECT lr.id, lr.loan_type, lr.amount, lr.tenure_months, lr.purpose, lr.status, lr.created_at, " +
                "u.id AS user_id, u.full_name, u.email, u.account_number " +
                "FROM loan_requests lr " +
                "JOIN users u ON u.id = lr.user_id " +
                "ORDER BY lr.created_at DESC";

        List<LoanRequestView> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                LoanRequestView row = new LoanRequestView();
                row.setId(rs.getInt("id"));
                row.setLoanType(rs.getString("loan_type"));
                row.setAmount(rs.getDouble("amount"));
                row.setTenureMonths(rs.getInt("tenure_months"));
                row.setPurpose(rs.getString("purpose"));
                row.setStatus(rs.getString("status"));
                row.setCreatedAt(rs.getTimestamp("created_at"));
                row.setUserId(rs.getInt("user_id"));
                row.setFullName(rs.getString("full_name"));
                row.setEmail(rs.getString("email"));
                row.setAccountNumber(rs.getLong("account_number"));
                rows.add(row);
            }
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
        }

        return rows;
    }

    public static class LoanRequestView {
        private int id;
        private String loanType;
        private double amount;
        private int tenureMonths;
        private String purpose;
        private String status;
        private Timestamp createdAt;
        private int userId;
        private String fullName;
        private String email;
        private long accountNumber;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getLoanType() { return loanType; }
        public void setLoanType(String loanType) { this.loanType = loanType; }
        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
        public int getTenureMonths() { return tenureMonths; }
        public void setTenureMonths(int tenureMonths) { this.tenureMonths = tenureMonths; }
        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public Timestamp getCreatedAt() { return createdAt; }
        public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public long getAccountNumber() { return accountNumber; }
        public void setAccountNumber(long accountNumber) { this.accountNumber = accountNumber; }
    }
}
