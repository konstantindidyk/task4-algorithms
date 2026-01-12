package com.banksim.domain;

import java.time.Instant;

public class Deposit {
    private final String id;
    private final String accountId;
    private final long principal;
    private final int termDays;
    private final double yearlyRate; // e.g. 0.12
    private final Instant openedAt;

    private long accruedInterest;

    public Deposit(String id, String accountId, long principal, int termDays, double yearlyRate, Instant openedAt) {
        this.id = id;
        this.accountId = accountId;
        this.principal = principal;
        this.termDays = termDays;
        this.yearlyRate = yearlyRate;
        this.openedAt = openedAt;
        this.accruedInterest = 0;
    }

    public String id() { return id; }
    public String accountId() { return accountId; }
    public long principal() { return principal; }
    public int termDays() { return termDays; }
    public double yearlyRate() { return yearlyRate; }
    public Instant openedAt() { return openedAt; }

    public long accruedInterest() { return accruedInterest; }
    public void addInterest(long amount) { accruedInterest += amount; }
}