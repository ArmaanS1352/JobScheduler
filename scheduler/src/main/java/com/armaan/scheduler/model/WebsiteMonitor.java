package com.armaan.scheduler.model;

import java.time.Instant;
import java.util.UUID;

import io.micrometer.common.lang.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name="website_monitors")
public class WebsiteMonitor {
    @Id 
    @GeneratedValue 
    private UUID id;

    private String url;
    private int intervalMinutes;
    private boolean enabled;

    @Nullable 
    String lastContentHash;

    @Nullable 
    private Instant lastCheckedAt;

    @Nullable 
    private Instant nextCheckAt;

    public WebsiteMonitor() {
        url = "";
        intervalMinutes = 0;
        enabled = true;
    }

    public WebsiteMonitor(String url, int intervalMinutes) {
        this.url = url;
        this.intervalMinutes = intervalMinutes;
        enabled = true;
        nextCheckAt = Instant.now();
        lastCheckedAt = null;
    }



    public UUID getUuid() {return id;}

    public void setURL (String url) {this.url = url;}
    public String getURL () { return url;}

    public void setIntervalMinutes (int intervalMinutes) {this.intervalMinutes = intervalMinutes;}
    public int getIntervalMinutes () {return intervalMinutes;}
    
    public void setEnabled(boolean enabled) {this.enabled = enabled;}
    public boolean isEnabled(){ return enabled;}

    public void setLastContentHash (String lastContentHash) {this.lastContentHash = lastContentHash;}
    public String getLastContentHash() {return lastContentHash;}

    public void setLastCheckedAt (Instant lastCheckedAt) {this.lastCheckedAt = lastCheckedAt;}
    public Instant getLastCheckedAt () {return lastCheckedAt;}

    public void setNextCheckAt (Instant nextCheckAt) {this.nextCheckAt = nextCheckAt;}
    public Instant getNextCheckAt () {return nextCheckAt;}
}
