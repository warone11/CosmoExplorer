package com.daw.cosmoexplorer.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.daw.cosmoexplorer.services.ActivitySummaryService;

@Component
public class ActivitySummaryScheduler {

    private final ActivitySummaryService summaryService;

    public ActivitySummaryScheduler(ActivitySummaryService summaryService) {
        this.summaryService = summaryService;
    }

    // Cada lunes a las 09:00 (resumen semanal de 7 días)
    @Scheduled(cron = "0 0 9 * * MON")
    public void sendWeeklySummary() {
        summaryService.sendSummaryToAllActiveUsers(7);
    }
}