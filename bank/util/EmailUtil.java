package com.bank.util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailUtil {

    private static final String FROM_EMAIL = "yourgmail@gmail.com";
    private static final String APP_PASSWORD = "nlx tal orl ydi apoh";

    public static void sendLoanEmail(String toEmail, String loanType, double amount) {
        final String fromEmail = FROM_EMAIL;
        final String password = APP_PASSWORD;

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Loan Application Submitted - Online Banking");

            String htmlContent =
                    "<h2>Loan Application Confirmation</h2>" +
                    "<p>Dear Customer,</p>" +
                    "<p>Your loan request has been successfully received.</p>" +
                    "<p><b>Loan Type:</b> " + loanType + "</p>" +
                    "<p><b>Amount:</b> &#8377;" + amount + "</p>" +
                    "<br><p>Our team will review your application shortly.</p>" +
                    "<br><p>Regards,<br>Online Banking Team</p>";

            message.setContent(htmlContent, "text/html; charset=UTF-8");
            Transport.send(message);
            System.out.println("Email sent successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
