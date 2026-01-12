package com.banksim.domain;

import java.time.Instant;

public class Transaction {
    public enum Type { DEPOSIT, WITHDRAW, TRANSFER, DEPOSIT_OPEN, LOAN_DISBURSE, LOAN_PAYMENT }

    private final String id;
    private final Type type;
    private final String fromAccountId;
    private final String toAccountId;
    private final long amount;
    private final Instant time;

    public Transaction(String id, Type type, String fromAccountId, String toAccountId, long amount, Instant time) {
        this.id = id;
        this.type = type;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.time = time;
    }

    public String id() { return id; }
    public Type type() { return type; }
    public String fromAccountId() { return fromAccountId; }
    public String toAccountId() { return toAccountId; }
    public long amount() { return amount; }
    public Instant time() { return time; }
}