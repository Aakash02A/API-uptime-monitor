package com.example.demo.incident;

import java.time.LocalDateTime;

public record IncidentResponse(
        Long id,
        Long monitorId,
        String status,
        LocalDateTime startedAt,
        LocalDateTime resolvedAt,
        String cause) {

    public static IncidentResponse from(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                incident.getMonitoredUrl().getId(),
                incident.isResolved() ? "RESOLVED" : "OPEN",
                incident.getStartedAt(),
                incident.getResolvedAt(),
                incident.getCause());
    }
}
