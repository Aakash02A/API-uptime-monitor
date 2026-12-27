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
    private final IncidentAiSummaryService incidentAiSummaryService;

    public IncidentController(
            IncidentService incidentService,
            IncidentAiSummaryService incidentAiSummaryService) {
        this.incidentService = incidentService;
        this.incidentAiSummaryService = incidentAiSummaryService;
    }

    @GetMapping
    @Operation(summary = "List monitor incidents", description = "Return the monitor's incident history, newest first.")
    public ResponseEntity<List<IncidentResponse>> getIncidents(@PathVariable("id") Long monitorId) {
        return ResponseEntity.ok(incidentService.getIncidents(monitorId));
    }

    @GetMapping("/{incidentId}/ai-summary")
    @Operation(
            summary = "Generate an incident diagnostic summary",
            description = "Analyze the incident and the monitor's 10 most recent ping logs using AI when configured, otherwise return a deterministic rule-based summary.")
    public ResponseEntity<IncidentAiSummaryResponse> getAiSummary(
            @PathVariable("id") Long monitorId,
            @PathVariable Long incidentId) {
        return ResponseEntity.ok(incidentAiSummaryService.summarize(monitorId, incidentId));
    }
}
