package com.banksim.services.factory;

import com.banksim.domain.Deposit;
import com.banksim.ports.DepositFactory;
import com.banksim.ports.DepositInterestStrategy;

import java.time.Instant;

public class DepositFactoryImpl implements DepositFactory {
    private final DepositInterestStrategy interestStrategy;

    public DepositFactoryImpl(DepositInterestStrategy interestStrategy) {
        this.interestStrategy = interestStrategy;
    }

    @Override
    public Deposit create(String depositId, String accountId, long amount, int days, Instant now) {
        double rate = interestStrategy.yearlyRate(days);
        return new Deposit(depositId, accountId, amount, days, rate, now);
    }
}