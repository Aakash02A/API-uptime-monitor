package com.example.demo.monitor;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MonitorService {

    private final MonitoredUrlRepository monitoredUrlRepository;

    public MonitorService(MonitoredUrlRepository monitoredUrlRepository) {
        this.monitoredUrlRepository = monitoredUrlRepository;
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
        monitoredUrlRepository.deleteById(id);
    }
}
