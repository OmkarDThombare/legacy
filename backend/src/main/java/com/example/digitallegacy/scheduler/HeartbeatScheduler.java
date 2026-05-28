package com.example.digitallegacy.scheduler;

import com.example.digitallegacy.service.HeartbeatService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HeartbeatScheduler {

    private final HeartbeatService heartbeatService;

    public HeartbeatScheduler(HeartbeatService heartbeatService) {
        this.heartbeatService = heartbeatService;
    }

    // Runs every 10 seconds to check and update statuses of expired heartbeats
    @Scheduled(fixedRate = 10000)
    public void runHeartbeatChecks() {
        heartbeatService.checkAllUserHeartbeats();
    }
}
