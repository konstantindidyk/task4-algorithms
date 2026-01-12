package com.banksim.services.loan;

import com.banksim.domain.Client;
import com.banksim.ports.LoanApprovalStrategy;
import com.banksim.ports.RandomProvider;

public class BasicLoanApprovalStrategy implements LoanApprovalStrategy {
    private final RandomProvider random;

    public BasicLoanApprovalStrategy(RandomProvider random) {
        this.random = random;
    }

    @Override
    public boolean approve(Client client, long amount, int months) {
        int base = Math.min(95, Math.max(5, client.riskScore()));
        int bonus = random.nextInt(-15, 15);
        int chance = clamp(base + bonus, 0, 100);

        // Нелинейные правила (ветвления)
        if (amount > 200_000) chance -= 10;
        if (months > 24) chance -= 10;

        chance = clamp(chance, 0, 100);
        return random.chance(chance);
    }

    @Override
    public double yearlyRate(Client client, long amount, int months) {
        return (client.riskScore() >= 70) ? 0.18 : 0.24;
    }

    @Override
    public String name() {
        return "BasicLoanApproval";
    }

    private int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}