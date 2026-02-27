package com.onlinebank.dao;

import com.onlinebank.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

public class PasswordResetDao {

    private String lastError;

    public String getLastError() {
        return lastError;
    }

    public boolean createOtp(int userId, String email, String otpCode, int maxAttempts, int expiryMinutes) {
        lastError = null;
        String invalidateSql = "UPDATE password_reset_otps SET used = 1 WHERE email = ? AND used = 0";
        String insertSql = "INSERT INTO password_reset_otps (user_id, email, otp_code, expires_at, attempts_used, max_attempts, used, created_at) VALUES (?, ?, ?, ?, 0, ?, 0, ?)";

        long now = System.currentTimeMillis();
        Timestamp nowTs = new Timestamp(now);
        Timestamp expiresTs = new Timestamp(now + expiryMinutes * 60L * 1000L);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement invalidatePs = con.prepareStatement(invalidateSql)) {
                invalidatePs.setString(1, email);
                invalidatePs.executeUpdate();
            }

            try (PreparedStatement insertPs = con.prepareStatement(insertSql)) {
                insertPs.setInt(1, userId);
                insertPs.setString(2, email);
                insertPs.setString(3, otpCode);
                insertPs.setTimestamp(4, expiresTs);
                insertPs.setInt(5, maxAttempts);
                insertPs.setTimestamp(6, nowTs);
                insertPs.executeUpdate();
            }

            con.commit();
            con.setAutoCommit(true);
            return true;
        } catch (Exception ex) {
            lastError = "Database error: " + ex.getMessage();
            return false;
        }
    }

    public OtpRecord findLatestActiveOtpByEmail(String email) {
        lastError = null;
        String sql = "SELECT id, user_id, email, otp_code, expires_at, attempts_used, max_attempts, used FROM password_reset_otps WHERE email = ? ORDER BY id DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    OtpRecord record = new OtpRecord();
                    record.setId(rs.getInt("id"));
                    record.setUserId(rs.getInt("user_id"));
                    record.setEmail(rs.getString("email"));
                    record.setOtpCode(rs.getString("otp_code"));
                    record.setExpiresAt(rs.getTimestamp("expires_at"));
                    record.setAttemptsUsed(rs.getInt("attempts_used"));
                    record.setMaxAttempts(rs.getInt("max_attempts"));
                    record.setUsed(rs.getBoolean("used"));
                    return record;
                }
            }
        } catch (Exception ex) {
            lastError = "Database error: " + ex.getMessage();
        }
        return null;
    }

    public boolean markUsed(int id) {
        return updateUsed(id, true);
    }

    public boolean incrementAttempts(int id) {
        lastError = null;
        String sql = "UPDATE password_reset_otps SET attempts_used = attempts_used + 1 WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            lastError = "Database error: " + ex.getMessage();
            return false;
        }
    }

    private boolean updateUsed(int id, boolean used) {
        lastError = null;
        String sql = "UPDATE password_reset_otps SET used = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, used);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            lastError = "Database error: " + ex.getMessage();
            return false;
        }
    }

    public static class OtpRecord {
        private int id;
        private int userId;
        private String email;
        private String otpCode;
        private Timestamp expiresAt;
        private int attemptsUsed;
        private int maxAttempts;
        private boolean used;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getUserId() {
            return userId;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getOtpCode() {
            return otpCode;
        }

        public void setOtpCode(String otpCode) {
            this.otpCode = otpCode;
        }

        public Timestamp getExpiresAt() {
            return expiresAt;
        }

        public void setExpiresAt(Timestamp expiresAt) {
            this.expiresAt = expiresAt;
        }

        public int getAttemptsUsed() {
            return attemptsUsed;
        }

        public void setAttemptsUsed(int attemptsUsed) {
            this.attemptsUsed = attemptsUsed;
        }

        public int getMaxAttempts() {
            return maxAttempts;
        }

        public void setMaxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
        }

        public boolean isUsed() {
            return used;
        }

        public void setUsed(boolean used) {
            this.used = used;
        }
    }
}
