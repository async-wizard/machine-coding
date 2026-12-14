package com.demo.app.dto;

import java.time.Instant;

// Response object for POST /echo.
public record EchoResponse(String id, String message, Instant createdAt) {}
