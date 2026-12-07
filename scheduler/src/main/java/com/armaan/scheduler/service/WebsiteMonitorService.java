package com.armaan.scheduler.service;

import org.springframework.stereotype.Service;

import com.armaan.scheduler.model.Job;
import com.armaan.scheduler.model.JobType;
import com.armaan.scheduler.model.MonitorCheck;
import com.armaan.scheduler.model.WebsiteMonitor;
import com.armaan.scheduler.repository.MonitorCheckRepository;
import com.armaan.scheduler.repository.WebsiteMonitorRepository;

import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service 
public class WebsiteMonitorService {
    private final JobService jobService;
    private final WebsiteMonitorRepository monitorRepository;
    private final MonitorCheckRepository monitorCheckRepository;

    public WebsiteMonitorService (WebsiteMonitorRepository monitorRepository, JobService jobService, MonitorCheckRepository monitorCheckRepository) {
        this.monitorRepository = monitorRepository;
        this.jobService = jobService;
        this.monitorCheckRepository = monitorCheckRepository;
    }

    public void createMonitor (String url, int intervalMinutes) {
        if (intervalMinutes <= 0 || intervalMinutes >= 10000) {
            return;
        }

        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")))
                return;

            String host = uri.getHost();
            if (host == null || host.trim().isEmpty())
                return;

        } catch (Exception e) {
            return;
        }


        WebsiteMonitor websiteMonitor = new WebsiteMonitor(url, intervalMinutes);
        monitorRepository.save(websiteMonitor);
    }

    public WebsiteMonitor getMonitor (UUID id) {
        return monitorRepository.findById(id).orElse(null);
    }

    public List<WebsiteMonitor> getAllMonitors() {
        return monitorRepository.findAll();
    }

    public List<WebsiteMonitor> getDueWebsiteMonitors() {
        return monitorRepository.findByEnabledTrueAndNextCheckAtBefore(Instant.now());
    }

    public void save (WebsiteMonitor websiteMonitor) {
        monitorRepository.save(websiteMonitor);
    }

    public WebsiteMonitor toggleMonitor (UUID id) {
        WebsiteMonitor mon = monitorRepository.findById(id).orElse(null);
        if (mon != null) {
            mon.setEnabled(!mon.isEnabled());
            monitorRepository.save(mon);
        }
        return mon;
    }

    public List<MonitorCheck> getMonitorChecks(UUID id) {
        return monitorCheckRepository.findByMonitor_IdOrderByCheckedAtDesc(id);
    }

    @Transactional 
    public void scheduleMonitorCheck (WebsiteMonitor mon) {
        Job job = new Job();
        job.setJobType(JobType.WEBSITE_MONITOR);
        job.setMonitor(mon);
        jobService.createJob(job);

        mon.setNextCheckAt(Instant.now().plusSeconds(mon.getIntervalMinutes() * 60));
        save(mon);
    }
}
