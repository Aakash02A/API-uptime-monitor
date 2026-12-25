package com.example.demo.monitor;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredUrlRepository extends JpaRepository<MonitoredUrl, Long> {

    List<MonitoredUrl> findByIsActiveTrue();
}
