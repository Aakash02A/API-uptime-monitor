package com.example.demo.monitor;

import com.example.demo.incident.IncidentRepository;
import com.example.demo.ping.PingLogRepository;
import com.example.demo.ping.PingLogResponse;
import com.example.demo.ping.PingLogSummaryProjection;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MonitorService {

    private final MonitoredUrlRepository monitoredUrlRepository;
    private final PingLogRepository pingLogRepository;
    private final IncidentRepository incidentRepository;

    public MonitorService(
            MonitoredUrlRepository monitoredUrlRepository,
            PingLogRepository pingLogRepository,
            IncidentRepository incidentRepository) {
        this.monitoredUrlRepository = monitoredUrlRepository;
        this.pingLogRepository = pingLogRepository;
        this.incidentRepository = incidentRepository;
    }

    public MonitorResponse createMonitor(CreateMonitorRequest request) {
        MonitoredUrl monitoredUrl = MonitoredUrl.builder()
                .name(request.name())
                .url(request.url())
                .checkIntervalSeconds(request.checkIntervalSeconds())
                .build();
        return MonitorResponse.from(monitoredUrlRepository.save(monitoredUrl));
    }

    @Transactional(readOnly = true)
    public List<MonitorResponse> getAllMonitors() {
        return monitoredUrlRepository.findAll().stream()
                .map(MonitorResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MonitorResponse getMonitorById(Long id) {
        return monitoredUrlRepository.findById(id)
                .map(MonitorResponse::from)
                .orElseThrow(() -> new MonitorNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<PingLogResponse> getRecentLogs(Long id, int limit) {
        requireMonitor(id);
        int boundedLimit = Math.max(1, Math.min(limit, 200));
        return pingLogRepository.findByMonitoredUrlIdOrderByCheckedAtDesc(
                        id, PageRequest.of(0, boundedLimit))
                .stream()
                .map(PingLogResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MonitorSummaryResponse getSummary(Long id, int hours) {
        MonitoredUrl monitor = monitoredUrlRepository.findById(id)
                .orElseThrow(() -> new MonitorNotFoundException(id));
        PingLogSummaryProjection aggregate = pingLogRepository.summarizeSince(
                id, LocalDateTime.now().minusHours(hours));
        long totalPings = aggregate.getTotalPings() == null ? 0 : aggregate.getTotalPings();
        long successfulPings = aggregate.getSuccessfulPings() == null ? 0 : aggregate.getSuccessfulPings();
        long failedPings = totalPings - successfulPings;
        double uptimePercentage = totalPings == 0
                ? 0.0
                : roundToTwoDecimals((successfulPings * 100.0) / totalPings);
        Double averageLatency = aggregate.getAverageLatencyMs();

        return new MonitorSummaryResponse(
                monitor.getId(),
                monitor.getName(),
                monitor.getUrl(),
                uptimePercentage,
                averageLatency == null ? 0.0 : roundToTwoDecimals(averageLatency),
                totalPings,
                successfulPings,
                failedPings,
                incidentRepository.countByMonitoredUrlIdAndIsResolvedFalse(id));
    }

    private void requireMonitor(Long id) {
        if (!monitoredUrlRepository.existsById(id)) {
            throw new MonitorNotFoundException(id);
        }
    }

    private double roundToTwoDecimals(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public void deleteMonitor(Long id) {
        if (!monitoredUrlRepository.existsById(id)) {
            throw new MonitorNotFoundException(id);
        }
        pingLogRepository.deleteByMonitoredUrlId(id);
        incidentRepository.deleteByMonitoredUrlId(id);
        monitoredUrlRepository.deleteById(id);
    }
}
