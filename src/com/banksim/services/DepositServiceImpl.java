package com.banksim.services;

import com.banksim.domain.Deposit;
import com.banksim.domain.Transaction;
import com.banksim.ports.AccountRepository;
import com.banksim.ports.DepositFactory;
import com.banksim.ports.DepositService;
import com.banksim.ports.TransactionRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class DepositServiceImpl implements DepositService {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final DepositFactory depositFactory;

    // In-memory store
    private final Map<String, Deposit> deposits = new HashMap<>();
    private final AtomicLong seq = new AtomicLong(2000);

    public DepositServiceImpl(AccountRepository accounts, TransactionRepository transactions, DepositFactory depositFactory) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.depositFactory = depositFactory;
    }

    private String id(String prefix) {
        return prefix + "-" + seq.incrementAndGet();
    }

    @Override
    public String openDeposit(String accountId, long amount, int days) {
        if (days <= 0) throw new IllegalArgumentException("days must be > 0");
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");

        var acc = accounts.findById(accountId).orElseThrow(() -> new IllegalArgumentException("Account not found"));

        acc.subtract(amount);
        accounts.save(acc);

        String depId = id("D");

        // Factory + Strategy внутри фабрики
        Deposit dep = depositFactory.create(depId, accountId, amount, days, Instant.now());
        deposits.put(depId, dep);

        transactions.save(new Transaction(id("T"), Transaction.Type.DEPOSIT_OPEN, accountId, null, amount, Instant.now()));
        return depId;
    }

    @Override
    public void accrueAll() {
        // simulation step: accrue 1 day interest for all deposits
        for (Deposit d : deposits.values()) {
            double daily = d.principal() * d.yearlyRate() / 365.0;
            long add = Math.max(1, Math.round(daily));
            d.addInterest(add);
        }
    }
}