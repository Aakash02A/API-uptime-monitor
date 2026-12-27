package com.example.demo.incident;

import com.example.demo.alert.AlertService;
import com.example.demo.monitor.MonitoredUrl;
import com.example.demo.monitor.MonitoredUrlRepository;
import com.example.demo.monitor.MonitorNotFoundException;
import com.example.demo.ping.PingLog;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class IncidentService {

    private static final int FAILURE_THRESHOLD = 3;

    private final IncidentRepository incidentRepository;
    private final MonitoredUrlRepository monitoredUrlRepository;
    private final AlertService alertService;

    public IncidentService(
            IncidentRepository incidentRepository,
            MonitoredUrlRepository monitoredUrlRepository,
            AlertService alertService) {
        this.incidentRepository = incidentRepository;
        this.monitoredUrlRepository = monitoredUrlRepository;
        this.alertService = alertService;
    }

    @Transactional
    public void handlePingResult(MonitoredUrl monitor, PingLog pingLog) {
        if (!pingLog.isUp()) {
            monitor.setConsecutiveFailures(monitor.getConsecutiveFailures() + 1);
            if (monitor.getConsecutiveFailures() >= FAILURE_THRESHOLD
                    && incidentRepository.findByMonitoredUrlIdAndIsResolvedFalse(monitor.getId()).isEmpty()) {
                Incident incident = Incident.builder()
                        .monitoredUrl(monitor)
                        .startedAt(pingLog.getCheckedAt())
                        .isResolved(false)
                        .cause(getCause(pingLog))
                        .build();
                incidentRepository.save(incident);
                alertService.sendIncidentOpenedAlert(monitor, incident);
                log.warn("Opened incident for monitor {} ({}): {}",
                        monitor.getId(), monitor.getUrl(), incident.getCause());
            }
        } else {
            if (monitor.getConsecutiveFailures() > 0) {
                monitor.setConsecutiveFailures(0);
            }
            incidentRepository.findByMonitoredUrlIdAndIsResolvedFalse(monitor.getId()).ifPresent(incident -> {
                incident.setResolvedAt(pingLog.getCheckedAt());
                incident.setResolved(true);
                incidentRepository.save(incident);
                alertService.sendIncidentResolvedAlert(monitor, incident);
                log.info("Resolved incident {} for monitor {}", incident.getId(), monitor.getId());
            });
        }

        monitoredUrlRepository.save(monitor);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> getIncidents(Long monitorId) {
        if (!monitoredUrlRepository.existsById(monitorId)) {
            throw new MonitorNotFoundException(monitorId);
        }
        return incidentRepository.findAllByMonitoredUrlIdOrderByStartedAtDesc(monitorId).stream()
                .map(IncidentResponse::from)
                .toList();
    }

    private String getCause(PingLog pingLog) {
        if (pingLog.getErrorMessage() != null && !pingLog.getErrorMessage().isBlank()) {
            return pingLog.getErrorMessage();
        }
        return "HTTP status code " + pingLog.getStatusCode();
    }
}
