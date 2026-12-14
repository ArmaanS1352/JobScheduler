package com.armaan.scheduler.model;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table (name = "website_snapshots")
public class WebsiteSnapshot {
    
    @Id
    @GeneratedValue
    private UUID id;

    @Column(columnDefinition = "TEXT")
    private String content;
    
    private String contentHash;
    private Instant createdAt;

    @ManyToOne
    @JoinColumn(name = "website_monitor_id")
    @JsonIgnore
    private WebsiteMonitor monitor;

    @Column(columnDefinition = "TEXT")
    private String changeAnalysis;

    public WebsiteSnapshot() {
        createdAt = Instant.now();
    }

    public WebsiteSnapshot(String content, String contentHash, WebsiteMonitor monitor) {
        this.content = content;
        this.contentHash = contentHash;
        this.monitor = monitor;
        createdAt = Instant.now();
    }




    public UUID getID() {return id;}

    public void setContent (String content) {this.content = content;}
    public String getContent() {return content;}

    public void setContentHash(String contentHash) {this.contentHash = contentHash;}
    public String getContentHash() {return contentHash;}

    public void setMonitor (WebsiteMonitor monitor) {this.monitor = monitor;}
    public WebsiteMonitor getMonitor () {return monitor; }

    public void setChangeAnalysis (String changeAnalysis) {this.changeAnalysis = changeAnalysis;}
    public String getChangeAnalysis () {return changeAnalysis;}

    public Instant getCreatedAt() {return createdAt;}
}
