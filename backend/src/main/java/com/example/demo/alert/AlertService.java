package com.example.demo.alert;

import com.example.demo.incident.Incident;
import com.example.demo.monitor.MonitoredUrl;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class AlertService {

    private final RestClient restClient;
    private final String webhookUrl;

    public AlertService(
            @Qualifier("alertRestClient") RestClient restClient,
            @Value("${alert.webhook.url:}") String webhookUrl) {
        this.restClient = restClient;
        this.webhookUrl = webhookUrl;
    }

    public void sendIncidentOpenedAlert(MonitoredUrl monitor, Incident incident) {
        String message = "Monitor '" + monitor.getName() + "' is DOWN: " + incident.getCause();
        sendAlert(new AlertPayload(
                "INCIDENT_OPENED",
                monitor.getName(),
                monitor.getUrl(),
                incident.getCause(),
                incident.getStartedAt(),
                message), true);
    }

    public void sendIncidentResolvedAlert(MonitoredUrl monitor, Incident incident) {
        String message = "Monitor '" + monitor.getName() + "' has recovered.";
        sendAlert(new AlertPayload(
                "INCIDENT_RESOLVED",
                monitor.getName(),
                monitor.getUrl(),
                incident.getCause(),
                incident.getResolvedAt(),
                message), false);
    }

    private void sendAlert(AlertPayload payload, boolean incidentOpened) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            if (incidentOpened) {
                log.warn("Incident alert (webhook not configured): event={} monitorName={} url={} cause={} timestamp={} message={}",
                        payload.event(), payload.monitorName(), payload.url(), payload.cause(),
                        payload.timestamp(), payload.message());
            } else {
                log.info("Incident alert (webhook not configured): event={} monitorName={} url={} cause={} timestamp={} message={}",
                        payload.event(), payload.monitorName(), payload.url(), payload.cause(),
                        payload.timestamp(), payload.message());
            }
            return;
        }

        try {
            restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception exception) {
            log.warn("Failed to send {} alert for monitor {} to webhook: {}",
                    payload.event(), payload.monitorName(), exception.getMessage());
        }
    }

    private record AlertPayload(
            String event,
            String monitorName,
            String url,
            String cause,
            LocalDateTime timestamp,
            String message) {
    }
}
