package com.banksim.infra;

import com.banksim.ports.RandomProvider;

import java.util.concurrent.ThreadLocalRandom;

public class JavaRandomProvider implements RandomProvider {
    @Override
    public int nextInt(int minInclusive, int maxInclusive) {
        return ThreadLocalRandom.current().nextInt(minInclusive, maxInclusive + 1);
    }

    @Override
    public double nextDouble(double minInclusive, double maxInclusive) {
        return ThreadLocalRandom.current().nextDouble(minInclusive, maxInclusive);
    }

    @Override
    public boolean chance(int percent) {
        if (percent <= 0) return false;
        if (percent >= 100) return true;
        return nextInt(1, 100) <= percent;
    }
}