package com.armaan.scheduler.scheduler;


import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.armaan.scheduler.model.WebsiteMonitor;
import com.armaan.scheduler.service.WebsiteMonitorService;

@Component  
public class WebsiteMonitorScheduler {
    private final WebsiteMonitorService websiteMonitorService;

    public WebsiteMonitorScheduler (WebsiteMonitorService websiteMonitorService) {
        this.websiteMonitorService = websiteMonitorService;
    }

    @Scheduled (fixedRate = 1000)
    public void processMonitors () {
        for (WebsiteMonitor mon : websiteMonitorService.getDueWebsiteMonitors()) {
            websiteMonitorService.scheduleMonitorCheck(mon);
        }
    }
}
