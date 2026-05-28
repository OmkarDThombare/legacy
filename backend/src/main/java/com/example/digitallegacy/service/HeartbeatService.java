package com.example.digitallegacy.service;

import com.example.digitallegacy.entity.HeartbeatLog;
import java.util.List;

public interface HeartbeatService {
    void triggerHeartbeat(String email, String ipAddress);
    List<HeartbeatLog> getHeartbeatLogs(String email);
    List<HeartbeatLog> getHeartbeatLogsForUser(Long userId);
    void checkAllUserHeartbeats();
}
