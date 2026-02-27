package com.onlinebank.controller;

import com.onlinebank.dao.UserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class VerifyRegistrationServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("registrationOtp") == null) {
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }
        request.setAttribute("mailWarning", session.getAttribute("registrationMailWarning"));
        request.setAttribute("otpPreview", session.getAttribute("registrationOtpPreview"));
        request.getRequestDispatcher("/WEB-INF/verify-registration.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("registrationOtp") == null
                || session.getAttribute("registrationEmail") == null) {
            request.setAttribute("error", "Session expired or invalid request. Please register again.");
            request.getRequestDispatcher("/WEB-INF/register.jsp").forward(request, response);
            return;
        }

        String actualOtp = (String) session.getAttribute("registrationOtp");
        String email = (String) session.getAttribute("registrationEmail");
        String enteredOtp = request.getParameter("otp");

        if (enteredOtp == null || enteredOtp.trim().isEmpty()) {
            request.setAttribute("error", "OTP is required.");
            request.getRequestDispatcher("/WEB-INF/verify-registration.jsp").forward(request, response);
            return;
        }

        if (actualOtp.equals(enteredOtp.trim())) {
            boolean verified = userDao.markVerified(email);
            if (verified) {
                session.removeAttribute("registrationOtp");
                session.removeAttribute("registrationEmail");
                session.removeAttribute("registrationMailWarning");
                session.removeAttribute("registrationOtpPreview");
                response.sendRedirect(request.getContextPath() + "/login?verified=1");
            } else {
                request.setAttribute("error", "System error while verifying account. Please contact support.");
                request.getRequestDispatcher("/WEB-INF/verify-registration.jsp").forward(request, response);
            }
        } else {
            request.setAttribute("error", "Invalid OTP. Please try again.");
            request.getRequestDispatcher("/WEB-INF/verify-registration.jsp").forward(request, response);
        }
    }
}
