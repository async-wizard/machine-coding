package com.demo.app.repository;

import com.demo.app.model.Item;
import java.util.List;
import java.util.Optional;

// Persistence boundary. In-memory today; swap for JPA/JDBC without touching the service.
public interface ItemRepository {
    Item save(Item item);
    Optional<Item> findById(String id);
    List<Item> findAll();
}
