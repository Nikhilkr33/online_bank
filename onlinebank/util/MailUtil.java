package com.onlinebank.util;

import java.io.InputStream;
import java.util.Properties;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MailUtil {

    private static final Properties FILE_CONFIG = loadFileConfig();

    private MailUtil() {
    }

    public static MailResult sendMail(String to, String subject, String body) {
        try {
            sendEmail(to, subject, body);
            return new MailResult(true, false, null);
        } catch (Exception ex) {
            return new MailResult(false, false, ex.getMessage());
        }
    }

    public static void sendEmail(String toEmail, String subject, String body) {
        final String fromEmail = "yourgmail@gmail.com";
        final String password = "abcdefghijklmnop"; // 16-digit app password

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        Session session = Session.getInstance(props,
                new jakarta.mail.Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(fromEmail, password);
                    }
                });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(toEmail));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            System.out.println("Email sent successfully");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Email sending failed: " + e.getMessage());
        }
    }

    private static String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean parseBoolean(String value, boolean fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return Boolean.parseBoolean(value.trim());
    }

    private static String firstNonBlank(String a, String b, String c) {
        String aTrim = trim(a);
        if (aTrim != null) {
            return aTrim;
        }
        String bTrim = trim(b);
        if (bTrim != null) {
            return bTrim;
        }
        return trim(c);
    }

    private static String readFileProperty(String keyA, String keyB) {
        return firstNonBlank(
                FILE_CONFIG.getProperty(keyA),
                FILE_CONFIG.getProperty(keyB),
                null
        );
    }

    private static Properties loadFileConfig() {
        Properties properties = new Properties();
        try (InputStream in = MailUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (Exception ignored) {
            // Ignore and fallback to env/system properties.
        }
        return properties;
    }

    public static class MailResult {
        private final boolean success;
        private final boolean demoMode;
        private final String error;

        public MailResult(boolean success, boolean demoMode, String error) {
            this.success = success;
            this.demoMode = demoMode;
            this.error = error;
        }

        public boolean isSuccess() {
            return success;
        }

        public boolean isDemoMode() {
            return demoMode;
        }

        public String getError() {
            return error;
        }
    }
}
