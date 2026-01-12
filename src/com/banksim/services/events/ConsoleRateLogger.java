package com.banksim.services.events;

import com.banksim.ports.ExchangeRateListener;

import java.util.Map;

public class ConsoleRateLogger implements ExchangeRateListener {
    @Override
    public void onRatesUpdated(Map<String, Double> ratesToUAH) {
        System.out.println("[Подія] Курси оновлено: USD/UAH=" + ratesToUAH.get("USD") + ", EUR/UAH=" + ratesToUAH.get("EUR"));
    }
}