package com.armaan.scheduler.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.armaan.scheduler.model.MonitorCheck;
import com.armaan.scheduler.model.WebsiteMonitor;
import com.armaan.scheduler.model.WebsiteSnapshot;
import com.armaan.scheduler.service.WebsiteMonitorService;
import org.springframework.web.bind.annotation.PostMapping;


@CrossOrigin (origins = "http://localhost:5173")
@RestController 
@RequestMapping ("website_monitors")
public class WebsiteMonitorController {
    private final WebsiteMonitorService websiteMonitorService;

    @Autowired 
    public WebsiteMonitorController (WebsiteMonitorService websiteMonitorService) {
        this.websiteMonitorService = websiteMonitorService;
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
    
}
