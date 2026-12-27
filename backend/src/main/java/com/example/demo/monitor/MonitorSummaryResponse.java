package com.example.demo.monitor;

public record MonitorSummaryResponse(
        Long monitorId,
        String name,
        String url,
        double uptimePercentage,
        double averageLatencyMs,
        long totalPings,
        long successfulPings,
        long failedPings,
        long openIncidentsCount) {
}
