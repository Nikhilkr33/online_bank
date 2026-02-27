package com.onlinebank.controller;

import com.onlinebank.dao.PasswordResetDao;
import com.onlinebank.dao.UserDao;
import com.onlinebank.model.User;
import com.onlinebank.util.MailUtil;
import com.onlinebank.util.OtpUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ForgotPasswordServlet extends HttpServlet {

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int OTP_MAX_ATTEMPTS = 5;

    private final UserDao userDao = new UserDao();
    private final PasswordResetDao passwordResetDao = new PasswordResetDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("otpExpiryMinutes", OTP_EXPIRY_MINUTES);
        request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        request.setAttribute("otpExpiryMinutes", OTP_EXPIRY_MINUTES);

        String action = request.getParameter("action");
        if ("sendOtp".equals(action)) {
            sendOtp(request, response);
            return;
        }

        if ("resetPassword".equals(action)) {
            resetPassword(request, response);
            return;
        }

        request.setAttribute("error", "Invalid action.");
        request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
    }

    private void sendOtp(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = trim(request.getParameter("email"));
        request.setAttribute("email", email);

        if (isBlank(email)) {
            request.setAttribute("error", "Email is required to send OTP.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        User user = userDao.findByEmail(email);
        if (user == null) {
            request.setAttribute("error", "No account found for this email.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        String otp = OtpUtil.generateNumericOtp(6);
        boolean otpSaved = passwordResetDao.createOtp(user.getId(), email, otp, OTP_MAX_ATTEMPTS, OTP_EXPIRY_MINUTES);
        if (!otpSaved) {
            request.setAttribute("error", passwordResetDao.getLastError() == null ? "Unable to generate OTP." : passwordResetDao.getLastError());
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        long otpExpiresAt = System.currentTimeMillis() + OTP_EXPIRY_MINUTES * 60L * 1000L;
        request.setAttribute("otpExpiresAt", otpExpiresAt);

        String subject = "Online Bank Password Reset OTP";
        String body = "Dear " + user.getFullName() + ",\n\n"
                + "Your password reset OTP is: " + otp + "\n"
                + "Registered Email: " + email + "\n"
                + "This OTP expires in " + OTP_EXPIRY_MINUTES + " minutes.\n"
                + "Maximum retries allowed: " + OTP_MAX_ATTEMPTS + ".\n\n"
                + "If you did not request this, please ignore this email.\n"
                + "Thank you,\nOnline Bank";

        MailUtil.MailResult mailResult = MailUtil.sendMail(email, subject, body);
        if (!mailResult.isSuccess()) {
            request.setAttribute("error", "OTP was generated but email failed: " + mailResult.getError());
            request.setAttribute("otpSent", true);
            request.setAttribute("devOtp", otp);
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }
        if (mailResult.isDemoMode()) {
            request.setAttribute("error", "Email delivery is in demo mode. Configure SMTP settings to receive OTP emails.");
            request.setAttribute("otpSent", true);
            request.setAttribute("devOtp", otp);
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        request.setAttribute("success", "OTP sent to your email. It expires in " + OTP_EXPIRY_MINUTES + " minutes.");
        request.setAttribute("otpSent", true);
        request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
    }

    private void resetPassword(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = trim(request.getParameter("email"));
        String otp = trim(request.getParameter("otp"));
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("email", email);
        request.setAttribute("otpSent", true);

        if (isBlank(email) || isBlank(otp) || isBlank(newPassword) || isBlank(confirmPassword)) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "New password and confirm password do not match.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        if (newPassword.length() < 6) {
            request.setAttribute("error", "Password must be at least 6 characters.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        PasswordResetDao.OtpRecord record = passwordResetDao.findLatestActiveOtpByEmail(email);
        if (record == null || record.isUsed()) {
            request.setAttribute("error", "No active OTP found. Please generate OTP again.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        request.setAttribute("otpExpiresAt", record.getExpiresAt() == null ? null : record.getExpiresAt().getTime());

        long now = System.currentTimeMillis();
        if (record.getExpiresAt() == null || record.getExpiresAt().getTime() < now) {
            passwordResetDao.markUsed(record.getId());
            request.setAttribute("error", "OTP expired. Please generate a new OTP.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        if (record.getAttemptsUsed() >= record.getMaxAttempts()) {
            passwordResetDao.markUsed(record.getId());
            request.setAttribute("error", "Maximum OTP attempts reached. Please request a new OTP.");
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        if (!otp.equals(record.getOtpCode())) {
            passwordResetDao.incrementAttempts(record.getId());
            PasswordResetDao.OtpRecord refreshed = passwordResetDao.findLatestActiveOtpByEmail(email);
            int attemptsLeft = refreshed == null ? 0 : Math.max(refreshed.getMaxAttempts() - refreshed.getAttemptsUsed(), 0);
            if (attemptsLeft <= 0 && refreshed != null) {
                passwordResetDao.markUsed(refreshed.getId());
                request.setAttribute("error", "Incorrect OTP. Retry limit reached. Generate a new OTP.");
            } else {
                request.setAttribute("error", "Incorrect OTP. Attempts left: " + attemptsLeft + ".");
                if (refreshed != null && refreshed.getExpiresAt() != null) {
                    request.setAttribute("otpExpiresAt", refreshed.getExpiresAt().getTime());
                }
            }
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        boolean updated = userDao.updatePasswordByEmail(email, newPassword);
        if (!updated) {
            request.setAttribute("error", userDao.getLastError() == null ? "Could not reset password." : userDao.getLastError());
            request.getRequestDispatcher("/WEB-INF/forgot-password.jsp").forward(request, response);
            return;
        }

        passwordResetDao.markUsed(record.getId());
        response.sendRedirect(request.getContextPath() + "/login?reset=1");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
