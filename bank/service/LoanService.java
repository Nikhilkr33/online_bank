package com.bank.service;

import com.bank.dao.LoanDAO;
import com.bank.util.EmailUtil;

public class LoanService {

    private final LoanDAO loanDAO = new LoanDAO();

    public void applyLoan(String email, String loanType, double amount) {
        loanDAO.saveLoan(email, loanType, amount);
        EmailUtil.sendLoanEmail(email, loanType, amount);
    }
}
