package com.demo.app.repository;

import com.demo.app.model.Item;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryItemRepository implements ItemRepository {

    private final Map<String, Item> store = new ConcurrentHashMap<>();

    @Override
    public Item save(Item item) {
        store.put(item.id(), item);
        return item;
    }

    @Override
    public Optional<Item> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Item> findAll() {
        return List.copyOf(store.values());
    }
}
