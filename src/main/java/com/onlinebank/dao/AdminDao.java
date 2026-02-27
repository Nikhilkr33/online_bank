package com.onlinebank.dao;

import com.onlinebank.util.DBConnection;
import com.onlinebank.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDao {

    private String lastError;

    public String getLastError() {
        return lastError;
    }

    public int countAdmins() {
        lastError = null;
        String sql = "SELECT COUNT(*) FROM admin_users";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return 0;
        }
    }

    public boolean createAdmin(String username, String password) {
        lastError = null;
        String sql = "INSERT INTO admin_users (username, password_hash) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }

    public boolean authenticate(String username, String password) {
        lastError = null;
        String sql = "SELECT password_hash FROM admin_users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String passwordHash = rs.getString("password_hash");
                return PasswordUtil.matches(password, passwordHash);
            }
        } catch (Exception e) {
            lastError = "Database error: " + e.getMessage();
            return false;
        }
    }
}
