package com.demo.app.controller;

import com.demo.app.dto.AlertRequest;
import com.demo.app.model.Incident;
import com.demo.app.service.AlertRequestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AlertRequestController {
    private final AlertRequestService service;

    public AlertRequestController(AlertRequestService service) {
        this.service = service;
    }

    @PostMapping("/alert")
    public Incident alert(@Valid @RequestBody AlertRequest req) {
        return service.ingest(req);
    }

    @GetMapping("/incidents")
    public List<Incident> incidents() {
        return service.list();
    }
}
