package com.example.demo.incident;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Optional<Incident> findByMonitoredUrlIdAndIsResolvedFalse(Long monitoredUrlId);

    Optional<Incident> findByIdAndMonitoredUrlId(Long id, Long monitoredUrlId);

    List<Incident> findAllByMonitoredUrlIdOrderByStartedAtDesc(Long monitoredUrlId);

    void deleteByMonitoredUrlId(Long monitoredUrlId);

    long countByMonitoredUrlIdAndIsResolvedFalse(Long monitoredUrlId);
}
