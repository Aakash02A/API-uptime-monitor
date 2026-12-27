package com.example.demo.ping;

import com.example.demo.monitor.MonitoredUrl;
import com.example.demo.monitor.MonitoredUrlRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PingScheduler {

    private final MonitoredUrlRepository monitoredUrlRepository;
    private final PingService pingService;
    private final ExecutorService pingExecutorService;

    public PingScheduler(
            MonitoredUrlRepository monitoredUrlRepository,
            PingService pingService,
            ExecutorService pingExecutorService) {
        this.monitoredUrlRepository = monitoredUrlRepository;
        this.pingService = pingService;
        this.pingExecutorService = pingExecutorService;
    }

    @Scheduled(fixedRate = 10000)
    public void pingDueMonitors() {
        LocalDateTime now = LocalDateTime.now();
        monitoredUrlRepository.findByIsActiveTrue().stream()
                .filter(monitor -> isDue(monitor, now))
                .forEach(monitor -> pingExecutorService.submit(() -> pingAndLog(monitor)));
    }

    private boolean isDue(MonitoredUrl monitor, LocalDateTime now) {
        LocalDateTime lastCheckedAt = monitor.getLastCheckedAt();
        return lastCheckedAt == null
                || Duration.between(lastCheckedAt, now).getSeconds() >= monitor.getCheckIntervalSeconds();
    }

    private void pingAndLog(MonitoredUrl monitor) {
        PingLog pingLog = pingService.pingUrl(monitor);
        log.info("Pinged {} ({}): status code {}, response time {} ms",
                monitor.getName(), monitor.getUrl(), pingLog.getStatusCode(), pingLog.getResponseTimeMs());
    }
}
