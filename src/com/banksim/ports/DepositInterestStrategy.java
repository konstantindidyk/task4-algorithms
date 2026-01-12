package com.banksim.ports;

public interface DepositInterestStrategy {
    double yearlyRate(int termDays);
    String name();
}