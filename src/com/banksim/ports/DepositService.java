package com.banksim.ports;

public interface DepositService {
    String openDeposit(String accountId, long amount, int days);
    void accrueAll();
}