package com.example.digitallegacy.serviceimpl;

import com.example.digitallegacy.entity.AuditLog;
import com.example.digitallegacy.repository.AuditLogRepository;
import com.example.digitallegacy.service.AuditService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void log(String actorRole, Long actorId, String actionPerformed, String remarks, String ipAddress) {
        AuditLog auditLog = AuditLog.builder()
                .actorRole(actorRole)
                .actorId(actorId)
                .actionPerformed(actionPerformed)
                .remarks(remarks)
                .ipAddress(ipAddress != null ? ipAddress : "127.0.0.1")
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);
    }

    @Override
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }
}
