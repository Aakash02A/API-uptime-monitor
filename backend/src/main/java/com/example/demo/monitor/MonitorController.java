package com.example.demo.monitor;

import com.example.demo.ping.PingLogResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitors")
public class MonitorController {

    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @PostMapping
    @Operation(summary = "Create a monitor", description = "Register a URL for periodic availability checks.")
    public ResponseEntity<MonitorResponse> createMonitor(@Valid @RequestBody CreateMonitorRequest request) {
        MonitorResponse response = monitorService.createMonitor(request);
        return ResponseEntity.created(URI.create("/api/monitors/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "List monitors", description = "Return all configured URL monitors.")
    public ResponseEntity<List<MonitorResponse>> getAllMonitors() {
        return ResponseEntity.ok(monitorService.getAllMonitors());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a monitor", description = "Return one monitor by its ID.")
    public ResponseEntity<MonitorResponse> getMonitorById(@PathVariable Long id) {
        return ResponseEntity.ok(monitorService.getMonitorById(id));
    }

    @GetMapping("/{id}/logs")
    @Operation(
            summary = "Get recent ping logs",
            description = "Return the newest ping results for a monitor; limit defaults to 50 and is capped at 200.")
    public ResponseEntity<List<PingLogResponse>> getMonitorLogs(
            @PathVariable Long id,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(monitorService.getRecentLogs(id, limit));
    }

    @GetMapping("/{id}/summary")
    @Operation(
            summary = "Get monitor analytics",
            description = "Return uptime, latency, ping counts, and open incident count for the requested number of hours.")
    public ResponseEntity<MonitorSummaryResponse> getMonitorSummary(
            @PathVariable Long id,
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(monitorService.getSummary(id, hours));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a monitor", description = "Delete a monitor and its ping log and incident history.")
    public ResponseEntity<Void> deleteMonitor(@PathVariable Long id) {
        monitorService.deleteMonitor(id);
        return ResponseEntity.noContent().build();
    }
}
