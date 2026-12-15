package com.armaan.scheduler.controller;

import com.armaan.scheduler.service.JobService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.armaan.scheduler.model.Job;
import com.armaan.scheduler.model.JobType;
import com.armaan.scheduler.model.MonitorCheck;
import com.armaan.scheduler.model.WebsiteMonitor;
import com.armaan.scheduler.model.WebsiteSnapshot;
import com.armaan.scheduler.service.WebsiteMonitorService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@CrossOrigin (origins = "http://localhost:5173")
@RestController 
@RequestMapping ("website_monitors")
public class WebsiteMonitorController {
    private final JobService jobService;
    private final WebsiteMonitorService websiteMonitorService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired 
    public WebsiteMonitorController (WebsiteMonitorService websiteMonitorService, JobService jobService) {
        this.websiteMonitorService = websiteMonitorService;
        this.jobService = jobService;
    }

    @PostMapping
    public void createMonitor(@RequestParam String url, @RequestParam int interval) {
        websiteMonitorService.createMonitor(url, interval);
    }

    @GetMapping 
    public List<WebsiteMonitor> getAllMonitors() {
        return websiteMonitorService.getAllMonitors();
    }
    
    @GetMapping ("/{id}")
    public WebsiteMonitor getMonitor (@PathVariable UUID id) {
        return websiteMonitorService.getMonitor(id);
    }

    @PatchMapping ("/{id}/toggle")
    public WebsiteMonitor toggleMonitor (@PathVariable UUID id) {
        return websiteMonitorService.toggleMonitor(id);
    }

    @GetMapping("/{id}/checks")
    public List<MonitorCheck> getMonitorChecks(@PathVariable UUID id) {
        return websiteMonitorService.getMonitorChecks(id);
    }

    @GetMapping("/{id}/snapshots")
    public List<WebsiteSnapshot> getWebsiteSnapshots (@PathVariable UUID id) {
        return websiteMonitorService.getWebsiteSnapshots(id);
    }

    @GetMapping("/{id}/snapshot")
    public WebsiteSnapshot getWebsiteSnapshot (@PathVariable UUID id) {
        return websiteMonitorService.getWebsiteSnapshot(id);
    }

    @PostMapping("/{id}/analyze-history")
    public ResponseEntity<?> analyzeHistory(@PathVariable UUID id) throws Exception{
        WebsiteMonitor monitor = websiteMonitorService.getMonitor(id);
        Map<String, String> payload = new HashMap<>();
        payload.put("operation", "HISTORY");
        payload.put("monitorId", id.toString());

        Job job = new Job();
        job.setJobType(JobType.AI);
        job.setMonitor(monitor);
        job.setPayload(objectMapper.writeValueAsString(payload));

        return ResponseEntity.ok(jobService.createJob(job));
    }
    
    
}
