package com.example.demo.ping;

public interface PingLogSummaryProjection {

    Long getTotalPings();

    Long getSuccessfulPings();

    Double getAverageLatencyMs();
}
