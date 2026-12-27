package com.example.demo.incident;

public record IncidentAiSummaryResponse(
        Long incidentId,
        Long monitorId,
        String summary,
        String source,
        int analyzedLogsCount) {
}
