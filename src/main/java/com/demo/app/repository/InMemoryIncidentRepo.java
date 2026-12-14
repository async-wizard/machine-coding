package com.demo.app.repository;

import com.demo.app.model.Incident;
import com.demo.app.model.Item;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryIncidentRepo implements IncidentRepo {
    private final Map<String, Incident> store = new ConcurrentHashMap<>();

    @Override
    public Incident save(Incident incident) {
        store.put(incident.id, incident);
        return incident;
    }



    @Override
    public List<Incident> findAll() {
        return List.copyOf(store.values());
    }
}
