package com.bank.controller;

import com.bank.service.LoanService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class LoanServlet extends HttpServlet {

    private final LoanService loanService = new LoanService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String loanType = request.getParameter("loanType");
        String amountRaw = request.getParameter("amount");

        double amount;
        try {
            amount = Double.parseDouble(amountRaw);
        } catch (Exception ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid loan amount.");
            return;
        }

        loanService.applyLoan(email, loanType, amount);
        response.sendRedirect("loanSuccess.jsp");
    }
}
