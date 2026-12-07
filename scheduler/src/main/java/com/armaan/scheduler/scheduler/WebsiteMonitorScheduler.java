package com.armaan.scheduler.scheduler;

import java.time.Instant;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.armaan.scheduler.model.Job;
import com.armaan.scheduler.model.JobType;
import com.armaan.scheduler.model.WebsiteMonitor;
import com.armaan.scheduler.service.JobService;
import com.armaan.scheduler.service.WebsiteMonitorService;

@Component  
public class WebsiteMonitorScheduler {
    private final WebsiteMonitorService websiteMonitorService;
    private final JobService jobService;

    public WebsiteMonitorScheduler (WebsiteMonitorService websiteMonitorService, JobService jobService) {
        this.websiteMonitorService = websiteMonitorService;
        this.jobService = jobService;
    }

    @Scheduled (fixedRate = 1000)
    public void processMonitors () {
        for (WebsiteMonitor mon : websiteMonitorService.getDueWebsiteMonitors()) {
            websiteMonitorService.scheduleMonitorCheck(mon);
        }
    }
}
