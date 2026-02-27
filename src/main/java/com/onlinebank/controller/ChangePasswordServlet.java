package com.onlinebank.controller;

import com.onlinebank.dao.UserDao;
import com.onlinebank.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class ChangePasswordServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/change-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (isBlank(currentPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            session.setAttribute("flashError", "All change password fields are required.");
            response.sendRedirect(request.getContextPath() + "/change-password");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            session.setAttribute("flashError", "New password and confirm password do not match.");
            response.sendRedirect(request.getContextPath() + "/change-password");
            return;
        }

        if (newPassword.length() < 6) {
            session.setAttribute("flashError", "New password must be at least 6 characters.");
            response.sendRedirect(request.getContextPath() + "/change-password");
            return;
        }

        User auth = userDao.login(user.getEmail(), currentPassword);
        if (auth == null) {
            session.setAttribute("flashError", "Current password is incorrect.");
            response.sendRedirect(request.getContextPath() + "/change-password");
            return;
        }

        boolean updated = userDao.updatePasswordByUserId(user.getId(), newPassword);
        if (!updated) {
            session.setAttribute("flashError", userDao.getLastError() == null ? "Unable to change password right now." : userDao.getLastError());
            response.sendRedirect(request.getContextPath() + "/change-password");
            return;
        }

        user.setPassword(newPassword);
        session.setAttribute("user", user);
        session.setAttribute("flashSuccess", "Password changed successfully.");
        response.sendRedirect(request.getContextPath() + "/change-password");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
