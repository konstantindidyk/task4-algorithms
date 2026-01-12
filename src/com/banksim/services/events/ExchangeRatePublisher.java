package com.banksim.services.events;

import com.banksim.ports.ExchangeRateListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExchangeRatePublisher {
    private final List<ExchangeRateListener> listeners = new ArrayList<>();

    public void subscribe(ExchangeRateListener listener) {
        listeners.add(listener);
    }

    public void notifyRates(Map<String, Double> ratesToUAH) {
        for (var l : listeners) {
            l.onRatesUpdated(ratesToUAH);
        }
    }
}