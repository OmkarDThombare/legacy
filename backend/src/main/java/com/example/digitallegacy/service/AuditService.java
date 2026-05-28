package com.example.digitallegacy.service;

import com.example.digitallegacy.entity.AuditLog;
import java.util.List;

public interface AuditService {
    void log(String actorRole, Long actorId, String actionPerformed, String remarks, String ipAddress);
    List<AuditLog> getAllAuditLogs();
}
