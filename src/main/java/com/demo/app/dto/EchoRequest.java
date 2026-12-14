package com.demo.app.dto;

import jakarta.validation.constraints.NotBlank;

// Request body for POST /echo. Validation annotations show input handling.
public record EchoRequest(@NotBlank String message) {}
