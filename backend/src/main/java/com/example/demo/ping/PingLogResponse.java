package com.example.demo.ping;

import java.time.LocalDateTime;

public record PingLogResponse(
        Long id,
        int statusCode,
        long responseTimeMs,
        boolean isUp,
        String errorMessage,
        LocalDateTime checkedAt) {

    public static PingLogResponse from(PingLog pingLog) {
        return new PingLogResponse(
                pingLog.getId(),
                pingLog.getStatusCode(),
                pingLog.getResponseTimeMs(),
                pingLog.isUp(),
                pingLog.getErrorMessage(),
                pingLog.getCheckedAt());
    }
}
