package com.banksim.ports;

public interface RandomProvider {
    int nextInt(int minInclusive, int maxInclusive);
    double nextDouble(double minInclusive, double maxInclusive);
    boolean chance(int percent); // 0..100
}