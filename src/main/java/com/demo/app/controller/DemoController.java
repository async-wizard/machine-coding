package com.demo.app.controller;

import com.demo.app.dto.EchoRequest;
import com.demo.app.dto.EchoResponse;
import com.demo.app.model.Item;
import com.demo.app.service.DemoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    private final DemoService service;

    public DemoController(DemoService service) {
        this.service = service;
    }

    @PostMapping("/echo")
    public EchoResponse echo(@Valid @RequestBody EchoRequest req) {
        return service.handle(req);
    }

    @GetMapping("/items")
    public List<Item> items() {
        return service.list();
    }
}
