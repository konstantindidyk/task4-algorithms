package com.banksim.ports;

public interface LoanService {
    String requestLoan(String clientId, long amount, int months);
    void payMonthly(String loanId);
    String loansInfoByClient(String clientId);
}