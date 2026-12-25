package com.example.demo.monitor;

import java.time.LocalDateTime;

public record MonitorResponse(
        Long id,
        String name,
        String url,
        int checkIntervalSeconds,
        boolean isActive,
        int consecutiveFailures,
        LocalDateTime lastCheckedAt,
        LocalDateTime createdAt) {

    public static MonitorResponse from(MonitoredUrl monitoredUrl) {
        return new MonitorResponse(
                monitoredUrl.getId(),
                monitoredUrl.getName(),
                monitoredUrl.getUrl(),
                monitoredUrl.getCheckIntervalSeconds(),
                monitoredUrl.isActive(),
                monitoredUrl.getConsecutiveFailures(),
                monitoredUrl.getLastCheckedAt(),
                monitoredUrl.getCreatedAt());
    }
}
