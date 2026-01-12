package com.example.banksim.ports;

import java.util.Map;

public interface ExchangeRateListener {
    void onRatesUpdated(Map<String, Double> ratesToUAH);
}