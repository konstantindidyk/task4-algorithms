package com.banksim.ports;

import com.banksim.domain.Loan;
import java.time.Instant;

public interface LoanFactory {
    Loan createApproved(String loanId, String clientId, long amount, int months, double yearlyRate, Instant now);
    Loan createRejected(String loanId, String clientId, long amount, int months, double yearlyRate, Instant now);
}