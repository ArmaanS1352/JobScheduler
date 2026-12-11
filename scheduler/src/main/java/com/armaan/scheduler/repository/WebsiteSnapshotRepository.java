package com.armaan.scheduler.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.armaan.scheduler.model.WebsiteSnapshot;

public interface WebsiteSnapshotRepository extends JpaRepository<WebsiteSnapshot, UUID>{
    List<WebsiteSnapshot> findByMonitor_IdOrderByCreatedAtAsc (UUID monitorID);
}
