package com.onlinebank.controller;

import com.onlinebank.dao.LoanRequestDao;
import com.onlinebank.model.User;
import com.onlinebank.util.MailUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Locale;

public class LoanRequestServlet extends HttpServlet {

    private final LoanRequestDao loanRequestDao = new LoanRequestDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/loan-request.jsp").forward(request, response);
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

        String loanType = request.getParameter("loanType");
        String amountRaw = request.getParameter("amount");
        String tenureRaw = request.getParameter("tenureMonths");
        String purpose = request.getParameter("purpose");

        if (isBlank(loanType) || isBlank(amountRaw) || isBlank(tenureRaw)) {
            session.setAttribute("flashError", "Loan type, amount, and tenure are required.");
            response.sendRedirect(request.getContextPath() + "/loan-request");
            return;
        }

        double amount;
        int tenureMonths;
        try {
            amount = Double.parseDouble(amountRaw);
            tenureMonths = Integer.parseInt(tenureRaw);
        } catch (NumberFormatException ex) {
            session.setAttribute("flashError", "Loan amount and tenure must be numeric.");
            response.sendRedirect(request.getContextPath() + "/loan-request");
            return;
        }

        if (amount <= 0 || tenureMonths <= 0) {
            session.setAttribute("flashError", "Loan amount and tenure must be greater than zero.");
            response.sendRedirect(request.getContextPath() + "/loan-request");
            return;
        }

        String purposeValue = purpose == null ? "" : purpose.trim();

        boolean saved = loanRequestDao.saveLoanRequest(user.getId(), loanType.trim(), amount, tenureMonths, purposeValue);
        if (!saved) {
            session.setAttribute("flashError", loanRequestDao.getLastError() == null ? "Unable to save loan request." : loanRequestDao.getLastError());
            response.sendRedirect(request.getContextPath() + "/loan-request");
            return;
        }

        String normalizedLoanType = loanType.trim();
        String customerMailTo = user.getEmail();
        String customerSubject = "Online Bank Loan Request Received - " + normalizedLoanType;
        String customerBody = "Dear " + user.getFullName() + ",\n\n"
                + "Your loan request has been submitted successfully.\n\n"
                + "Name: " + user.getFullName() + "\n"
                + "Registered Email: " + user.getEmail() + "\n"
                + "Account Number: " + user.getAccountNumber() + "\n"
                + "Loan Type: " + normalizedLoanType + "\n"
                + "Requested Loan Amount: Rs " + String.format(Locale.US, "%.2f", amount) + "\n"
                + "Tenure (months): " + tenureMonths + "\n"
                + "Purpose: " + (purposeValue.isEmpty() ? "N/A" : purposeValue) + "\n\n"
                + "Our team will review your request and update the status soon.\n"
                + "Thank you,\nOnline Bank";

        MailUtil.MailResult customerMailResult = MailUtil.sendMail(customerMailTo, customerSubject, customerBody);

        String loanDeskMailTo = firstNonBlank(
                System.getenv("ONLINEBANK_LOAN_MAIL_TO"),
                System.getProperty("onlinebank.loan.mail.to")
        );
        MailUtil.MailResult loanDeskResult = null;
        if (!isBlank(loanDeskMailTo) && !loanDeskMailTo.equalsIgnoreCase(customerMailTo)) {
            String loanDeskSubject = "New Loan Request - " + normalizedLoanType;
            String loanDeskBody = "Customer Name: " + user.getFullName() + "\n"
                    + "Customer Email: " + user.getEmail() + "\n"
                    + "Account Number: " + user.getAccountNumber() + "\n"
                    + "Loan Type: " + normalizedLoanType + "\n"
                    + "Requested Loan Amount: Rs " + String.format(Locale.US, "%.2f", amount) + "\n"
                    + "Tenure (months): " + tenureMonths + "\n"
                    + "Purpose: " + (purposeValue.isEmpty() ? "N/A" : purposeValue);
            loanDeskResult = MailUtil.sendMail(loanDeskMailTo, loanDeskSubject, loanDeskBody);
        }

        String successMessage = "Loan request submitted successfully.";
        if (customerMailResult.isSuccess() && !customerMailResult.isDemoMode()) {
            successMessage = successMessage + " Confirmation email sent to your registered email.";
        } else if (customerMailResult.isDemoMode()) {
            successMessage = successMessage + " Email delivery is in demo mode.";
            session.setAttribute("flashWarning", "SMTP is in demo mode. Configure SMTP settings to receive real emails.");
        } else {
            session.setAttribute("flashWarning", "Loan request saved, but confirmation email could not be sent: " + customerMailResult.getError());
        }

        if (loanDeskResult != null && !loanDeskResult.isSuccess()) {
            session.setAttribute("flashWarning",
                    firstNonBlank((String) session.getAttribute("flashWarning"), "")
                            + (session.getAttribute("flashWarning") == null ? "" : " ")
                            + "Admin copy email failed.");
        }

        session.setAttribute("flashSuccess", successMessage);

        response.sendRedirect(request.getContextPath() + "/loan-request");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String firstNonBlank(String a, String fallback) {
        if (a != null && !a.trim().isEmpty()) {
            return a.trim();
        }
        return fallback;
    }
}
