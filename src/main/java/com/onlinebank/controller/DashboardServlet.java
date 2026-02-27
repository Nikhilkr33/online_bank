package com.onlinebank.controller;

import com.onlinebank.dao.UserDao;
import com.onlinebank.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class DashboardServlet extends HttpServlet {

    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (session != null) {
            String success = (String) session.getAttribute("flashSuccess");
            String error = (String) session.getAttribute("flashError");
            if (success != null) {
                request.setAttribute("success", success);
                session.removeAttribute("flashSuccess");
            }
            if (error != null) {
                request.setAttribute("error", error);
                session.removeAttribute("flashError");
            }
        }

        List<User> allUsers = userDao.getAllUsers();
        request.setAttribute("allUsers", allUsers);
        request.setAttribute("totalUsers", allUsers.size());
        request.setAttribute("totalVisits", userDao.getTotalUserVisits());

        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/dashboard.jsp").forward(request, response);
    }
}
