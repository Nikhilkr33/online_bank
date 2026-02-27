package com.onlinebank.controller;

import com.onlinebank.dao.AdminDao;
import com.onlinebank.dao.LoanRequestDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class AdminLoanRequestsServlet extends HttpServlet {

    private final LoanRequestDao loanRequestDao = new LoanRequestDao();
    private final AdminDao adminDao = new AdminDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession(true);

        if ("logout".equalsIgnoreCase(action)) {
            session.removeAttribute("adminAuthenticated");
            response.sendRedirect(request.getContextPath() + "/admin/loans");
            return;
        }

        int adminCount = adminDao.countAdmins();
        request.setAttribute("needsSetup", adminCount == 0);
        if (adminDao.getLastError() != null) {
            request.setAttribute("error", adminDao.getLastError());
        }

        boolean adminAuthenticated = Boolean.TRUE.equals(session.getAttribute("adminAuthenticated"));
        if (!adminAuthenticated || adminCount == 0) {
            request.setAttribute("adminAuthenticated", false);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        List<LoanRequestDao.LoanRequestView> requests = loanRequestDao.getAllLoanRequests();
        request.setAttribute("adminAuthenticated", true);
        request.setAttribute("loanRequests", requests);
        if (loanRequestDao.getLastError() != null) {
            request.setAttribute("error", loanRequestDao.getLastError());
        }
        request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = trim(request.getParameter("action"));

        if ("setup".equalsIgnoreCase(action)) {
            createFirstAdmin(request, response);
            return;
        }

        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");
        if (isBlank(username) || isBlank(password)) {
            request.setAttribute("error", "Admin username and password are required.");
            request.setAttribute("adminAuthenticated", false);
            request.setAttribute("needsSetup", adminDao.countAdmins() == 0);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        boolean authenticated = adminDao.authenticate(username, password);
        if (!authenticated) {
            String err = adminDao.getLastError();
            request.setAttribute("error", err == null ? "Invalid admin credentials." : err);
            request.setAttribute("adminAuthenticated", false);
            request.setAttribute("needsSetup", adminDao.countAdmins() == 0);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("adminAuthenticated", true);
        response.sendRedirect(request.getContextPath() + "/admin/loans");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private void createFirstAdmin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int adminCount = adminDao.countAdmins();
        if (adminCount > 0) {
            request.setAttribute("error", "Admin already configured. Please login.");
            request.setAttribute("needsSetup", false);
            request.setAttribute("adminAuthenticated", false);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (isBlank(username) || isBlank(password) || isBlank(confirmPassword)) {
            request.setAttribute("error", "All setup fields are required.");
            request.setAttribute("needsSetup", true);
            request.setAttribute("adminAuthenticated", false);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        if (password.length() < 6) {
            request.setAttribute("error", "Admin password must be at least 6 characters.");
            request.setAttribute("needsSetup", true);
            request.setAttribute("adminAuthenticated", false);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Password and confirm password do not match.");
            request.setAttribute("needsSetup", true);
            request.setAttribute("adminAuthenticated", false);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        boolean created = adminDao.createAdmin(username, password);
        if (!created) {
            String err = adminDao.getLastError();
            request.setAttribute("error", err == null ? "Unable to create admin account." : err);
            request.setAttribute("needsSetup", true);
            request.setAttribute("adminAuthenticated", false);
            request.getRequestDispatcher("/WEB-INF/admin-loans.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("adminAuthenticated", true);
        response.sendRedirect(request.getContextPath() + "/admin/loans");
    }
}
