package com.banksim.ports;

import com.banksim.domain.Client;

public interface LoanApprovalStrategy {
    boolean approve(Client client, long amount, int months);
    double yearlyRate(Client client, long amount, int months);
    String name();
}