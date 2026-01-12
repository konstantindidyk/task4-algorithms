package com.banksim.infra;

import com.banksim.domain.Transaction;
import com.banksim.ports.TransactionRepository;

import java.util.*;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final Map<String, List<Transaction>> byAccount = new HashMap<>();

    @Override
    public void save(Transaction tx) {
        if (tx.fromAccountId() != null) {
            byAccount.computeIfAbsent(tx.fromAccountId(), k -> new ArrayList<>()).add(tx);
        }
        if (tx.toAccountId() != null && !Objects.equals(tx.toAccountId(), tx.fromAccountId())) {
            byAccount.computeIfAbsent(tx.toAccountId(), k -> new ArrayList<>()).add(tx);
        }
    }

    @Override
    public List<Transaction> findByAccountId(String accountId) {
        return byAccount.getOrDefault(accountId, List.of());
    }
}