package com.example.demo.ping;

import com.example.demo.monitor.MonitoredUrl;
import com.example.demo.monitor.MonitoredUrlRepository;
import com.example.demo.incident.IncidentService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class PingService {

    private final RestClient restClient;
    private final PingLogRepository pingLogRepository;
    private final MonitoredUrlRepository monitoredUrlRepository;
    private final IncidentService incidentService;

    public PingService(
            RestClient pingRestClient,
            PingLogRepository pingLogRepository,
            MonitoredUrlRepository monitoredUrlRepository,
            IncidentService incidentService) {
        this.restClient = pingRestClient;
        this.pingLogRepository = pingLogRepository;
        this.monitoredUrlRepository = monitoredUrlRepository;
        this.incidentService = incidentService;
    }

    public PingLog pingUrl(MonitoredUrl monitoredUrl) {
        long startNanos = System.nanoTime();
        int statusCode = 0;
        String errorMessage = null;
        boolean isUp = false;

        try {
            statusCode = restClient.get()
                    .uri(monitoredUrl.getUrl())
                    .exchange((request, response) -> response.getStatusCode().value());
            isUp = statusCode >= 200 && statusCode <= 299;
        } catch (RestClientException exception) {
            errorMessage = shortenError(exception);
        }

        long responseTimeMs = (System.nanoTime() - startNanos) / 1_000_000;
        LocalDateTime checkedAt = LocalDateTime.now();
        monitoredUrl.setLastCheckedAt(checkedAt);
        monitoredUrlRepository.save(monitoredUrl);

        PingLog pingLog = PingLog.builder()
                .monitoredUrl(monitoredUrl)
                .statusCode(statusCode)
                .responseTimeMs(responseTimeMs)
                .isUp(isUp)
                .errorMessage(errorMessage)
                .checkedAt(checkedAt)
                .build();
        PingLog savedLog = pingLogRepository.save(pingLog);
        incidentService.handlePingResult(monitoredUrl, savedLog);
        return savedLog;
    }

    private String shortenError(RestClientException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            message = exception.getClass().getSimpleName();
        }
        return message.length() <= 255 ? message : message.substring(0, 255);
    }
}
