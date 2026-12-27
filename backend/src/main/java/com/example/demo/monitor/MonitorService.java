package com.example.demo.monitor;

import com.example.demo.incident.IncidentRepository;
import com.example.demo.ping.PingLogRepository;
import java.util.List;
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

    public void deleteMonitor(Long id) {
        if (!monitoredUrlRepository.existsById(id)) {
            throw new MonitorNotFoundException(id);
        }
        pingLogRepository.deleteByMonitoredUrlId(id);
        incidentRepository.deleteByMonitoredUrlId(id);
        monitoredUrlRepository.deleteById(id);
    }
}
