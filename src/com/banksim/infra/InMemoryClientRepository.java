package com.banksim.infra;

import com.banksim.domain.Client;
import com.banksim.ports.ClientRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryClientRepository implements ClientRepository {
    private final Map<String, Client> clients = new HashMap<>();

    @Override
    public void save(Client client) {
        clients.put(client.id(), client);
    }

    @Override
    public Optional<Client> findById(String id) {
        return Optional.ofNullable(clients.get(id));
    }
}