package com.example.demo.ping;

import java.time.LocalDateTime;

public record PingResponse(
        int statusCode,
        long responseTimeMs,
        boolean isUp,
        String errorMessage,
        LocalDateTime checkedAt) {

    public static PingResponse from(PingLog pingLog) {
        return new PingResponse(
                pingLog.getStatusCode(),
                pingLog.getResponseTimeMs(),
                pingLog.isUp(),
                pingLog.getErrorMessage(),
                pingLog.getCheckedAt());
    }
}
