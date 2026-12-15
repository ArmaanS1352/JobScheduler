package com.armaan.scheduler.model;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity 
@Table(name="monitor_checks")
public class MonitorCheck {

    @GeneratedValue 
    @Id 
    private UUID id;

    @ManyToOne 
    @JsonIgnore 
    private WebsiteMonitor monitor;

    @OneToOne 
    @JoinColumn (name="job_id", unique=true)
    private Job job;

    private Instant checkedAt;
    private boolean available;
    private Integer httpStatusCode;
    private Long responseTimeMs;
    private boolean contentChanged;
    private String errorMessage;

    @OneToOne
    @JoinColumn(name = "snapshot_id")
    private WebsiteSnapshot snapshot;

    public MonitorCheck() {
        //only needed for JPA to instantiate entities when loading from database
    }

    public MonitorCheck(WebsiteMonitor monitor, Job job) {
        this.monitor = monitor;
        this.job = job;
        this.checkedAt = Instant.now();
    }


    public UUID getUuid () {return id;}

    public void setMonitor (WebsiteMonitor monitor) {this.monitor = monitor;}
    public WebsiteMonitor getMonitor () {return monitor; }

    public void setJob (Job job) {this.job = job;}
    public Job getJob () {return job;}

    public void setHttpStatusCode (Integer httpStatusCode) {this.httpStatusCode = httpStatusCode; }
    public Integer getHttpStatusCode() {return httpStatusCode; }

    public void setAvailable (boolean available) { this.available = available;}
    public boolean isAvailable () { return available; }

    public Instant getCheckedAt () {return checkedAt;}

    public void setResponseTimeMs (Long responseTimeMs) { this.responseTimeMs = responseTimeMs;}
    public Long getResponseTimeMs () { return responseTimeMs; }

    public void setContentChanged (boolean contentChanged) {this.contentChanged = contentChanged;}
    public boolean isContentChanged () {return contentChanged;}
    
    public void setErrorMessage (String errorMessage) {this.errorMessage = errorMessage;}
    public String getErrorMessage () {return errorMessage;}

    public void setSnapshot (WebsiteSnapshot snapshot) {this.snapshot = snapshot;}
    public UUID getSnapshotId () {return snapshot != null ? snapshot.getID() : null;}
}
