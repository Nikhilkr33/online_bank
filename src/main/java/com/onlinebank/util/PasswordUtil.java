package com.onlinebank.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean matches(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) {
            return false;
        }

        if (isBcryptHash(storedPassword)) {
            try {
                return BCrypt.checkpw(plainPassword, storedPassword);
            } catch (Exception ignored) {
                return false;
            }
        }

        return plainPassword.equals(storedPassword);
    }

    public static boolean isBcryptHash(String value) {
        return value != null && value.startsWith("$2") && value.length() >= 59;
    }
}
