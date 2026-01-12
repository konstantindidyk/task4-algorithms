package com.banksim.services.factory;

import com.banksim.domain.Loan;
import com.banksim.ports.LoanFactory;

import java.time.Instant;

public class LoanFactoryImpl implements LoanFactory {
    @Override
    public Loan createApproved(String loanId, String clientId, long amount, int months, double yearlyRate, Instant now) {
        return new Loan(loanId, clientId, amount, months, yearlyRate, now, Loan.Status.ACTIVE);
    }

    @Override
    public Loan createRejected(String loanId, String clientId, long amount, int months, double yearlyRate, Instant now) {
        return new Loan(loanId, clientId, amount, months, yearlyRate, now, Loan.Status.REJECTED);
    }
}