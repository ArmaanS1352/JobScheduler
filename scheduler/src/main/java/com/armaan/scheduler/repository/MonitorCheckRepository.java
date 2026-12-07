package com.armaan.scheduler.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.armaan.scheduler.model.MonitorCheck;

public interface MonitorCheckRepository extends JpaRepository<MonitorCheck, UUID> {
    List<MonitorCheck> findByMonitor_IdOrderByCheckedAtDesc(UUID id);
}
