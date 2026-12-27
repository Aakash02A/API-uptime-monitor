package com.example.demo.ping;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PingLogRepository extends JpaRepository<PingLog, Long> {

    List<PingLog> findTop20ByMonitoredUrlIdOrderByCheckedAtDesc(Long monitoredUrlId);

    void deleteByMonitoredUrlId(Long monitoredUrlId);
}
