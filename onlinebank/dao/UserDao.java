package com.onlinebank.dao;

import com.onlinebank.model.User;
import com.onlinebank.util.DBConnection;
import com.onlinebank.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {

    private String lastError;

    public String getLastError() {
        return lastError;
    }

    public boolean registerUser(User user) {
        lastError = null;
        String sql = "INSERT INTO users (full_name, email, password, account_number, balance) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordUtil.hash(user.getPassword()));
            ps.setLong(4, user.getAccountNumber());
            ps.setDouble(5, user.getBalance());

            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (message.contains("email")) {
                lastError = "This email is already registered.";
            } else if (message.contains("account_number")) {
                lastError = "This account number is already in use.";
            } else {
                lastError = "Duplicate data found. Use a different email/account number.";
            }
            return false;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }

    public boolean accountNumberExists(long accountNumber) {
        String sql = "SELECT 1 FROM users WHERE account_number = ? LIMIT 1";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return true;
        }
    }

    public User login(String email, String password) {
        lastError = null;
        String sql = "SELECT id, full_name, email, password, account_number, balance, verified, login_count, last_login_at FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                User user = mapUser(rs);
                String storedPassword = user.getPassword();
                if (!PasswordUtil.matches(password, storedPassword)) {
                    return null;
                }

                // Gradual migration of legacy plain-text passwords to BCrypt.
                if (!PasswordUtil.isBcryptHash(storedPassword)) {
                    updatePasswordByUserId(user.getId(), password);
                    user.setPassword(PasswordUtil.hash(password));
                }
                recordUserVisit(user.getId());
                user.setLoginCount(user.getLoginCount() + 1);

                return user;
            }
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return null;
        }
    }

    public User findByEmail(String email) {
        lastError = null;
        String sql = "SELECT id, full_name, email, password, account_number, balance, verified, login_count, last_login_at FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
        }

        return null;
    }

    public boolean updatePasswordByUserId(int userId, String newPassword) {
        lastError = null;
        String sql = "UPDATE users SET password = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hash(newPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }

    public boolean updatePasswordByEmail(String email, String newPassword) {
        lastError = null;
        String sql = "UPDATE users SET password = ? WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hash(newPassword));
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }

    public boolean markVerified(String email) {
        lastError = null;
        String sql = "UPDATE users SET verified = TRUE WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }

    public List<User> getAllUsers() {
        lastError = null;
        String sql = "SELECT id, full_name, email, password, account_number, balance, verified, login_count, last_login_at " +
                "FROM users ORDER BY id DESC";

        List<User> users = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
        }
        return users;
    }

    public int getTotalUserVisits() {
        lastError = null;
        String sql = "SELECT COALESCE(SUM(login_count), 0) AS total_visits FROM users";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("total_visits");
            }
            return 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return 0;
        }
    }

    private void recordUserVisit(int userId) {
        String sql = "UPDATE users SET login_count = login_count + 1, last_login_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (Exception ignored) {
            // Visit tracking should not block login if this update fails.
        }
    }

    private User mapUser(ResultSet rs) throws Exception {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setAccountNumber(rs.getLong("account_number"));
        user.setBalance(rs.getDouble("balance"));
        user.setVerified(rs.getBoolean("verified"));
        user.setLoginCount(rs.getInt("login_count"));
        user.setLastLoginAt(rs.getTimestamp("last_login_at"));
        return user;
    }
}
