package com.demo.app.service;

import com.demo.app.dto.EchoRequest;
import com.demo.app.dto.EchoResponse;
import com.demo.app.model.Item;
import com.demo.app.repository.ItemRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DemoService {

    private static final Logger log = LoggerFactory.getLogger(DemoService.class);

    private final ItemRepository items;

    public DemoService(ItemRepository items) {
        this.items = items;
    }

    public EchoResponse handle(EchoRequest req) {
        Item item = new Item("item-" + UUID.randomUUID(), req.message(), Instant.now());
        items.save(item);
        log.info("stored item {} message={}", item.id(), item.message());
        return new EchoResponse(item.id(), item.message(), item.createdAt());
    }

    public List<Item> list() {
        return items.findAll();
    }
}
