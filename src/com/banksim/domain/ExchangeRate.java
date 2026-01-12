package com.banksim.domain;

public class ExchangeRate {
    private final String base;   // e.g. USD
    private final String quote;  // e.g. UAH
    private final double rate;   // 1 base = rate quote

    public ExchangeRate(String base, String quote, double rate) {
        this.base = base;
        this.quote = quote;
        this.rate = rate;
    }

    public String base() { return base; }
    public String quote() { return quote; }
    public double rate() { return rate; }

    @Override
    public String toString() {
        return base + "/" + quote + " = " + rate;
    }
}