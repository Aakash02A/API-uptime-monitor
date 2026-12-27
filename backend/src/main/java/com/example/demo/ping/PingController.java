package com.example.demo.ping;

import com.example.demo.monitor.MonitorNotFoundException;
import com.example.demo.monitor.MonitoredUrl;
import com.example.demo.monitor.MonitoredUrlRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitors/{id}/ping")
public class PingController {

    private final PingService pingService;
    private final MonitoredUrlRepository monitoredUrlRepository;

    public PingController(PingService pingService, MonitoredUrlRepository monitoredUrlRepository) {
        this.pingService = pingService;
        this.monitoredUrlRepository = monitoredUrlRepository;
    }

    @PostMapping
    public ResponseEntity<PingResponse> pingMonitor(@PathVariable Long id) {
        MonitoredUrl monitoredUrl = monitoredUrlRepository.findById(id)
                .orElseThrow(() -> new MonitorNotFoundException(id));
        return ResponseEntity.ok(PingResponse.from(pingService.pingUrl(monitoredUrl)));
    }
}
