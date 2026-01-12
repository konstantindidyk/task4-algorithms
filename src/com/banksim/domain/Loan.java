package com.banksim.domain;

import java.time.Instant;

public class Loan {
    public enum Status { APPROVED, REJECTED, ACTIVE, CLOSED }

    private final String id;
    private final String clientId;
    private final long principal;
    private final int months;
    private final double yearlyRate;
    private final Instant createdAt;

    private Status status;
    private long remaining;

    public Loan(String id, String clientId, long principal, int months, double yearlyRate, Instant createdAt, Status status) {
        this.id = id;
        this.clientId = clientId;
        this.principal = principal;
        this.months = months;
        this.yearlyRate = yearlyRate;
        this.createdAt = createdAt;
        this.status = status;
        this.remaining = (status == Status.APPROVED || status == Status.ACTIVE) ? principal : 0;
    }

    public String id() { return id; }
    public String clientId() { return clientId; }
    public long principal() { return principal; }
    public int months() { return months; }
    public double yearlyRate() { return yearlyRate; }
    public Instant createdAt() { return createdAt; }

    public Status status() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public long remaining() { return remaining; }
    public void reduceRemaining(long amount) {
        remaining = Math.max(0, remaining - amount);
        if (remaining == 0) status = Status.CLOSED;
    }
}