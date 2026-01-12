package com.banksim.services.interest;

import com.banksim.ports.DepositInterestStrategy;

public class ConservativeDepositStrategy implements DepositInterestStrategy {
    @Override
    public double yearlyRate(int termDays) {
        return switch (termDays) {
            case 30 -> 0.10;
            case 90 -> 0.12;
            case 180 -> 0.14;
            default -> 0.08;
        };
    }

    @Override
    public String name() {
        return "Conservative";
    }
}