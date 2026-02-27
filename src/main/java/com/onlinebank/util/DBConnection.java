package com.onlinebank.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

public class DBConnection {

    private static final Properties FILE_CONFIG = loadFileConfig();

    private static final String HOST = firstNonBlank(
            System.getenv("ONLINEBANK_DB_HOST"),
            System.getProperty("onlinebank.db.host"),
            FILE_CONFIG.getProperty("onlinebank.db.host"),
            "localhost"
    );
    private static final String PORT = firstNonBlank(
            System.getenv("ONLINEBANK_DB_PORT"),
            System.getProperty("onlinebank.db.port"),
            FILE_CONFIG.getProperty("onlinebank.db.port"),
            "3306"
    );
    private static final String DB_NAME = firstNonBlank(
            System.getenv("ONLINEBANK_DB_NAME"),
            System.getProperty("onlinebank.db.name"),
            FILE_CONFIG.getProperty("onlinebank.db.name"),
            "online_banking"
    );
    private static final String CONFIGURED_USER = firstNonBlank(
            System.getenv("ONLINEBANK_DB_USER"),
            System.getProperty("onlinebank.db.user"),
            FILE_CONFIG.getProperty("onlinebank.db.user"),
            "root"
    );

    private static final String JDBC_PARAMS = "serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String ROOT_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/?" + JDBC_PARAMS;
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + "?" + JDBC_PARAMS;

    private static volatile boolean initialized = false;
    private static volatile boolean driverLoaded = false;
    private static volatile String resolvedUser = null;
    private static volatile String resolvedPassword = null;

    public static Connection getConnection() {
        try {
            ensureDriverLoaded();
            ensureDatabaseAndTables();
            return DriverManager.getConnection(DB_URL, resolvedUser, resolvedPassword);
        } catch (Exception e) {
            throw new RuntimeException("Unable to connect to MySQL: " + e.getMessage(), e);
        }
    }

    private static void ensureDriverLoaded() throws Exception {
        if (driverLoaded) {
            return;
        }

        synchronized (DBConnection.class) {
            if (driverLoaded) {
                return;
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverLoaded = true;
        }
    }

    private static void ensureDatabaseAndTables() throws Exception {
        if (initialized) {
            return;
        }

        synchronized (DBConnection.class) {
            if (initialized) {
                return;
            }

            String[] credentials = resolveWorkingCredentials();
            resolvedUser = credentials[0];
            resolvedPassword = credentials[1];

            try (Connection rootConnection = DriverManager.getConnection(ROOT_URL, resolvedUser, resolvedPassword);
                 Statement statement = rootConnection.createStatement()) {

                statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                statement.executeUpdate("USE " + DB_NAME);

                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS users (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "full_name VARCHAR(100) NOT NULL, " +
                                "email VARCHAR(120) NOT NULL UNIQUE, " +
                                "password VARCHAR(255) NOT NULL, " +
                                "account_number BIGINT NOT NULL UNIQUE, " +
                                "balance DOUBLE NOT NULL DEFAULT 0.0, " +
                                "verified TINYINT(1) NOT NULL DEFAULT 0, " +
                                "login_count INT NOT NULL DEFAULT 0, " +
                                "last_login_at TIMESTAMP NULL" +
                                ")"
                );
                migrateUsersVerifiedColumn(statement);
                migrateUsersVisitColumns(statement);

                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS loan_requests (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "user_id INT NOT NULL, " +
                                "loan_type VARCHAR(60) NOT NULL, " +
                                "amount DOUBLE NOT NULL, " +
                                "tenure_months INT NOT NULL, " +
                                "purpose VARCHAR(255), " +
                                "status VARCHAR(30) NOT NULL DEFAULT 'PENDING', " +
                                "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                                ")"
                );

                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS password_reset_otps (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "user_id INT NOT NULL, " +
                                "email VARCHAR(120) NOT NULL, " +
                                "otp_code VARCHAR(10) NOT NULL, " +
                                "expires_at TIMESTAMP NOT NULL, " +
                                "attempts_used INT NOT NULL DEFAULT 0, " +
                                "max_attempts INT NOT NULL DEFAULT 5, " +
                                "used TINYINT(1) NOT NULL DEFAULT 0, " +
                                "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                                ")"
                );

                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS admin_users (" +
                                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                                "username VARCHAR(80) NOT NULL UNIQUE, " +
                                "password_hash VARCHAR(255) NOT NULL, " +
                                "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP" +
                                ")"
                );
            }

            initialized = true;
        }
    }

    private static void migrateUsersVerifiedColumn(Statement statement) {
        try {
            statement.executeUpdate(
                    "ALTER TABLE users ADD COLUMN verified TINYINT(1) NOT NULL DEFAULT 0"
            );
            // Accounts created before OTP verification existed should remain usable.
            statement.executeUpdate("UPDATE users SET verified = 1");
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || !message.toLowerCase().contains("duplicate column name")) {
                throw new RuntimeException("Failed to migrate users.verified column: " + ex.getMessage(), ex);
            }
        }
    }

    private static void migrateUsersVisitColumns(Statement statement) {
        try {
            statement.executeUpdate(
                    "ALTER TABLE users ADD COLUMN login_count INT NOT NULL DEFAULT 0"
            );
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || !message.toLowerCase().contains("duplicate column name")) {
                throw new RuntimeException("Failed to migrate users.login_count column: " + ex.getMessage(), ex);
            }
        }

        try {
            statement.executeUpdate(
                    "ALTER TABLE users ADD COLUMN last_login_at TIMESTAMP NULL"
            );
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || !message.toLowerCase().contains("duplicate column name")) {
                throw new RuntimeException("Failed to migrate users.last_login_at column: " + ex.getMessage(), ex);
            }
        }
    }

    private static String[] resolveWorkingCredentials() throws Exception {
        Set<String> users = new LinkedHashSet<>();
        users.add(CONFIGURED_USER);
        users.add("root");
        users.add("admin");

        Set<String> passwords = new LinkedHashSet<>();
        addIfPresent(passwords, System.getenv("ONLINEBANK_DB_PASSWORD"));
        addIfPresent(passwords, System.getProperty("onlinebank.db.password"));
        addIfPresent(passwords, FILE_CONFIG.getProperty("onlinebank.db.password"));
        passwords.add("root");
        passwords.add("admin");
        passwords.add("1234");
        passwords.add("password");
        passwords.add("");

        Exception lastError = null;
        for (String user : users) {
            for (String password : passwords) {
                try (Connection ignored = DriverManager.getConnection(ROOT_URL, user, password)) {
                    return new String[]{user, password};
                } catch (Exception ex) {
                    lastError = ex;
                }
            }
        }

        throw new RuntimeException(
                "Access denied for MySQL. Set ONLINEBANK_DB_USER and ONLINEBANK_DB_PASSWORD " +
                        "or update src/main/resources/db.properties",
                lastError
        );
    }

    private static void addIfPresent(Set<String> set, String value) {
        if (value != null) {
            set.add(value.trim());
        }
    }

    private static String firstNonBlank(String a, String b, String c, String fallback) {
        if (a != null && !a.trim().isEmpty()) {
            return a.trim();
        }
        if (b != null && !b.trim().isEmpty()) {
            return b.trim();
        }
        if (c != null && !c.trim().isEmpty()) {
            return c.trim();
        }
        return fallback;
    }

    private static Properties loadFileConfig() {
        Properties properties = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (Exception ignored) {
            // Use defaults if file is missing or unreadable.
        }
        return properties;
    }
}
