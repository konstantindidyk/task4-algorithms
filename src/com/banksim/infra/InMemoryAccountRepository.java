package com.banksim.infra;

import com.banksim.domain.Account;
import com.banksim.ports.AccountRepository;

import java.util.*;

public class InMemoryAccountRepository implements AccountRepository {
    private final Map<String, Account> accounts = new HashMap<>();

    @Override
    public void save(Account account) {
        accounts.put(account.id(), account);
    }

    @Override
    public Optional<Account> findById(String id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public List<Account> findByClientId(String clientId) {
        List<Account> result = new ArrayList<>();
        for (Account a : accounts.values()) {
            if (a.clientId().equals(clientId)) result.add(a);
        }
        return result;
    }
}