package com.example.demo.incident;

public class IncidentNotFoundException extends RuntimeException {

    public IncidentNotFoundException(Long id, Long monitorId) {
        super("Incident with id " + id + " was not found for monitor " + monitorId);
    }
}
