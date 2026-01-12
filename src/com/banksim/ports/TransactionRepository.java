package com.banksim.ports;

import com.banksim.domain.Transaction;

import java.util.List;

public interface TransactionRepository {
    void save(Transaction tx);
    List<Transaction> findByAccountId(String accountId);
}