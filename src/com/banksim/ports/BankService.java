package com.banksim.ports;

public interface BankService {
    String createClient(String name, int riskScore);
    String openAccount(String clientId, String currency);

    void deposit(String accountId, long amount);
    void withdraw(String accountId, long amount);
    void transfer(String fromAccountId, String toAccountId, long amount);

    String openDeposit(String accountId, long amount, int days);
    void accrueDeposits();

    String requestLoan(String clientId, long amount, int months);
    void payLoanMonthly(String loanId);

    void updateExchangeRates();
    String clientSummary(String clientId);
}