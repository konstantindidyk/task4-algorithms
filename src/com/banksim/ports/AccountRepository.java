package com.banksim.ports;

import com.banksim.domain.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    void save(Account account);
    Optional<Account> findById(String id);
    List<Account> findByClientId(String clientId);
}