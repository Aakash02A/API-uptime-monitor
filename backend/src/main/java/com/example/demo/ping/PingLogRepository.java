package com.example.demo.ping;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PingLogRepository extends JpaRepository<PingLog, Long> {

    List<PingLog> findTop20ByMonitoredUrlIdOrderByCheckedAtDesc(Long monitoredUrlId);

    List<PingLog> findTop10ByMonitoredUrlIdOrderByCheckedAtDesc(Long monitoredUrlId);

    void deleteByMonitoredUrlId(Long monitoredUrlId);

    List<PingLog> findByMonitoredUrlIdOrderByCheckedAtDesc(Long monitoredUrlId, Pageable pageable);

    @Query("select count(p) as totalPings, "
            + "sum(case when p.isUp = true then 1 else 0 end) as successfulPings, "
            + "avg(p.responseTimeMs) as averageLatencyMs "
            + "from PingLog p where p.monitoredUrl.id = :monitorId and p.checkedAt >= :since")
    PingLogSummaryProjection summarizeSince(
            @Param("monitorId") Long monitorId,
            @Param("since") LocalDateTime since);
}
