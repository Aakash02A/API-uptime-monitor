package com.example.demo.incident;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitors/{id}/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    @Operation(summary = "List monitor incidents", description = "Return the monitor's incident history, newest first.")
    public ResponseEntity<List<IncidentResponse>> getIncidents(@PathVariable("id") Long monitorId) {
        return ResponseEntity.ok(incidentService.getIncidents(monitorId));
    }
}
