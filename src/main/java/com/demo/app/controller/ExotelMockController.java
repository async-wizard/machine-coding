package com.demo.app.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

// Stands in for the Exotel voice API so the alert flow runs end to end without real
// credentials. Point downstream.base-url at the real endpoint to use the live service.
@RestController
public class ExotelMockController {
    private static final Logger log = LoggerFactory.getLogger(ExotelMockController.class);

    @PostMapping("/call")
    public Map<String, String> call(@RequestBody Map<String, String> body) {
        String callSid = "mock-" + UUID.randomUUID();
        log.info("[exotel-mock] dialing {} msg=\"{}\" callSid={}", body.get("to"), body.get("message"), callSid);
        return Map.of(
                "callSid", callSid,
                "to", body.getOrDefault("to", ""),
                "status", "queued");
    }
}
