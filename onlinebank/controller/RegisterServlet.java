package com.onlinebank.controller;

import com.onlinebank.dao.UserDao;
import com.onlinebank.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import com.onlinebank.util.MailUtil;
import com.onlinebank.util.OtpUtil;

import java.io.IOException;

public class RegisterServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String balanceRaw = request.getParameter("balance");
        String accountNumberRaw = request.getParameter("accountNumber");

        if (isBlank(fullName) || isBlank(email) || isBlank(password) || isBlank(balanceRaw)
                || isBlank(accountNumberRaw)) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            return;
        }

        double balance;
        try {
            balance = Double.parseDouble(balanceRaw);
        } catch (NumberFormatException ex) {
            request.setAttribute("error", "Balance must be numeric.");
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            return;
        }

        if (balance < 0) {
            request.setAttribute("error", "Opening balance cannot be negative.");
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            return;
        }

        long accountNumber;
        try {
            accountNumber = Long.parseLong(accountNumberRaw.trim());
        } catch (NumberFormatException ex) {
            request.setAttribute("error", "Account number must be numeric.");
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            return;
        }

        int digits = String.valueOf(accountNumber).length();
        if (accountNumber <= 0 || digits < 6 || digits > 18) {
            request.setAttribute("error", "Account number must be 6 to 18 digits.");
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            return;
        }

        User user = new User();
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setPassword(password);
        user.setBalance(balance);
        user.setAccountNumber(accountNumber);

        boolean saved = userDao.registerUser(user);
        if (saved) {
            String otp = OtpUtil.generateNumericOtp(6);
            HttpSession session = request.getSession(true);
            session.setAttribute("registrationOtp", otp);
            session.setAttribute("registrationEmail", user.getEmail());

            String subject = "Online Bank Registration OTP";
            String body = "Dear " + user.getFullName() + ",\n\n"
                    + "Your OTP for registration is: " + otp + "\n"
                    + "Please enter this OTP to verify your account.\n\n"
                    + "Thank you,\nOnline Bank";

            MailUtil.MailResult mailResult = MailUtil.sendMail(user.getEmail(), subject, body);
            if (!mailResult.isSuccess()) {
                session.setAttribute("registrationMailWarning", "OTP generated but email failed: " + mailResult.getError());
                session.setAttribute("registrationOtpPreview", otp);
            } else if (mailResult.isDemoMode()) {
                session.setAttribute("registrationMailWarning", "Email is running in demo mode. Configure SMTP settings for real delivery.");
                session.setAttribute("registrationOtpPreview", otp);
            } else {
                session.removeAttribute("registrationMailWarning");
                session.removeAttribute("registrationOtpPreview");
            }

            response.sendRedirect(request.getContextPath() + "/verify-registration");
            return;
        }

        String dbError = userDao.getLastError();
        request.setAttribute("error", dbError == null ? "Registration failed. Please try again." : dbError);
        request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
