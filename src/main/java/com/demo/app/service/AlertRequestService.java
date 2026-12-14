package com.demo.app.service;

import com.demo.app.dto.AlertRequest;
import com.demo.app.model.Incident;
import com.demo.app.model.NotificationStatus;
import com.demo.app.model.Severity;
import com.demo.app.model.Status;
import com.demo.app.repository.IncidentRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AlertRequestService {
    private static final Logger log = LoggerFactory.getLogger(AlertRequestService.class);

    private static final Map<String, String> PHONES = Map.of(
            "svc-payments", "+919900112233",
            "svc-checkout", "+919900445566",
            "svc-search", "+919900778899");

    private final IncidentRepo incidents;
    private final RestClient exotel;

    private final int maxAttempts;
    private final long initialBackoffMs;
    private final double backoffMultiplier;

    public AlertRequestService(IncidentRepo incidents,
                               RestClient exotel,
                               @Value("${downstream-retry.max-attempts}") int maxAttempts,
                               @Value("${downstream-retry.initial-backoff-ms}") long initialBackoffMs,
                               @Value("${downstream-retry.backoff-multiplier}") double backoffMultiplier) {
        this.incidents = incidents;
        this.exotel = exotel;
        this.maxAttempts = maxAttempts;
        this.initialBackoffMs = initialBackoffMs;
        this.backoffMultiplier = backoffMultiplier;
    }

    public Incident ingest(AlertRequest req) {
        String id = "inc-" + UUID.randomUUID();
        Incident inc = new Incident(id, req.serviceId(), req.severity(), req.title());
        inc.notificationStatus = NotificationStatus.SKIPPED;
        incidents.save(inc);
        log.info("stored incident {} service={} severity={}", inc.id, inc.serviceId, inc.severity);

        if (req.severity() == Severity.CRITICAL) {
            call(inc);
        }
        return inc;
    }

    private void call(Incident inc) {
        String to = PHONES.get(inc.serviceId);
        if (to == null) {
            log.warn("no phone mapped for service {}, skipping call", inc.serviceId);
            return;
        }

        long backoff = initialBackoffMs;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                Map<?, ?> response = exotel.post()
                        .uri("/call")
                        .body(Map.of("to", to, "message", inc.title))
                        .retrieve()
                        .body(Map.class);

                Object sid = response == null ? null : response.get("callSid");
                inc.notificationStatus = NotificationStatus.SENT;
                inc.status = Status.NOTIFIED;
                log.info("notified {} for incident {} callSid={}", to, inc.id, sid);
                return;
            } catch (RestClientResponseException e) {
                boolean retry = e.getStatusCode().value() >= 500 || e.getStatusCode().value() == 429;
                log.warn("exotel call failed for incident {} attempt {}/{} status {}",
                        inc.id, attempt, maxAttempts, e.getStatusCode().value());
                if (!retry || attempt == maxAttempts) {
                    break;
                }
            } catch (RestClientException e) {
                // connect/read timeouts, etc. - worth retrying
                log.warn("exotel call error for incident {} attempt {}/{}: {}",
                        inc.id, attempt, maxAttempts, e.getMessage());
                if (attempt == maxAttempts) {
                    break;
                }
            }
            sleep(backoff);
            backoff = (long) (backoff * backoffMultiplier);
        }

        inc.notificationStatus = NotificationStatus.FAILED;
        log.error("giving up on exotel call for incident {} after {} attempts", inc.id, maxAttempts);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public List<Incident> list() {
        return incidents.findAll();
    }
}
