package com.banksim.ports;

import com.banksim.domain.Client;

import java.util.Optional;

public interface ClientRepository {
    void save(Client client);
    Optional<Client> findById(String id);
}