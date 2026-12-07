package com.armaan.scheduler.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.armaan.scheduler.model.MonitorCheck;
import com.armaan.scheduler.model.WebsiteMonitor;


public interface  WebsiteMonitorRepository extends JpaRepository<WebsiteMonitor, UUID> {
    List<WebsiteMonitor> findByEnabledTrueAndNextCheckAtBefore(Instant now);
}
