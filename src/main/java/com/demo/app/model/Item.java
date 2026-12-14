package com.demo.app.model;

import java.time.Instant;

// The stored entity. A record today; becomes a @Entity when a DB is added.
public record Item(String id, String message, Instant createdAt) {}
