package com.onlinebank.util;

import java.security.SecureRandom;

public class OtpUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtil() {
    }

    public static String generateNumericOtp(int digits) {
        if (digits <= 0) {
            throw new IllegalArgumentException("digits must be greater than zero");
        }

        int bound = (int) Math.pow(10, digits);
        int min = (int) Math.pow(10, digits - 1);
        int otp = RANDOM.nextInt(bound - min) + min;
        return String.valueOf(otp);
    }
}
