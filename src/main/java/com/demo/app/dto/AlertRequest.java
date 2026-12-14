package com.demo.app.dto;

import com.demo.app.model.Severity;

public record AlertRequest(
        String serviceId,
        Severity severity,
        String title,
        String dedupKey

) {
}

/**
 * POST /alert
 * {
 *  "serviceId":  "svc-payments",
 *  "severity":   "CRITICAL",              // INFO | WARNING | CRITICAL
 *  "title":      "Payment gateway timeout",
 *  "dedupKey":   "payments-latency-001"
 * }
 *
 */
