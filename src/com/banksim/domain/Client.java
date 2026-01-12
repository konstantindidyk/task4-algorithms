package com.banksim.domain;

public class Client {
    private final String id;
    private final String name;
    private final int riskScore; // 0..100 (higher = better)

    public Client(String id, String name, int riskScore) {
        this.id = id;
        this.name = name;
        this.riskScore = riskScore;
    }

    public String id() { return id; }
    public String name() { return name; }
    public int riskScore() { return riskScore; }
}