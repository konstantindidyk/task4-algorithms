package com.banksim.domain;

public class Account {
    private final String id;
    private final String clientId;
    private final String currency; // UAH/USD/EUR
    private long balance;

    public Account(String id, String clientId, String currency) {
        this.id = id;
        this.clientId = clientId;
        this.currency = currency;
        this.balance = 0;
    }

    public String id() { return id; }
    public String clientId() { return clientId; }
    public String currency() { return currency; }

    public long balance() { return balance; }

    public void add(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
        balance += amount;
    }

    public void subtract(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be > 0");
        if (balance < amount) throw new IllegalStateException("Insufficient funds");
        balance -= amount;
    }
}