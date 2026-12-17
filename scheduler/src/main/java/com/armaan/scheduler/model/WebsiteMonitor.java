package com.armaan.scheduler.model;

import java.time.Instant;
import java.util.UUID;

import io.micrometer.common.lang.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name="website_monitors")
public class WebsiteMonitor {
    @Id 
    @GeneratedValue 
    private UUID id;

    @Column(columnDefinition = "TEXT")
    private String url;

    @Column (name = "monitor_interval")
    private int interval;
    private boolean enabled;

    @Nullable 
    String lastContentHash;

    @Nullable 
    private Instant lastCheckedAt;

    @Nullable 
    private Instant nextCheckAt;

    private Instant createdAt;

    @OneToOne 
    @JoinColumn (name = "latest_check_id", nullable = true)
    private MonitorCheck latestCheck;

    @OneToOne
    @JoinColumn (name = "latest_snapshot_id", nullable = true)
    private WebsiteSnapshot latestSnapshot;

    @Column (columnDefinition = "TEXT", name = "latest_history_analysis", nullable = true)
    private String historyAnalysis;

    public WebsiteMonitor() {
        url = "";
        interval = 0;
        enabled = true;
        createdAt = Instant.now();
    }

    public WebsiteMonitor(String url, int interval) {
        this.url = url;
        this.interval = interval;
        enabled = true;
        nextCheckAt = Instant.now();
        lastCheckedAt = null;
        createdAt = Instant.now();
    }



    public UUID getUuid() {return id;}

    public void setURL (String url) {this.url = url;}
    public String getURL () { return url;}

    public void setinterval (int interval) {this.interval = interval;}
    public int getinterval () {return interval;}
    
    public void setEnabled(boolean enabled) {this.enabled = enabled;}
    public boolean isEnabled(){ return enabled;}

    public void setLastContentHash (String lastContentHash) {this.lastContentHash = lastContentHash;}
    public String getLastContentHash() {return lastContentHash;}

    public void setLastCheckedAt (Instant lastCheckedAt) {this.lastCheckedAt = lastCheckedAt;}
    public Instant getLastCheckedAt () {return lastCheckedAt;}

    public void setNextCheckAt (Instant nextCheckAt) {this.nextCheckAt = nextCheckAt;}
    public Instant getNextCheckAt () {return nextCheckAt;}

    public void setLatestCheck (MonitorCheck latestCheck) {this.latestCheck = latestCheck;}
    public MonitorCheck getLatestCheck () {return latestCheck;}

    public void setLatestSnapshot (WebsiteSnapshot latestSnapshot) {this.latestSnapshot = latestSnapshot;}
    public WebsiteSnapshot getLatestSnapshot () {return latestSnapshot;}

    public void setHistoryAnalysis(String historyAnalysis) {this.historyAnalysis = historyAnalysis;}
    public String getHistoryAnalysis () {return historyAnalysis;}

    public Instant getCreatedAt() {return createdAt;}
}
