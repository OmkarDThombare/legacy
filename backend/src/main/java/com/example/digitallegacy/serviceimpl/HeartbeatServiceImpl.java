package com.example.digitallegacy.serviceimpl;

import com.example.digitallegacy.entity.HeartbeatLog;
import com.example.digitallegacy.entity.NomineeRelationship;
import com.example.digitallegacy.entity.User;
import com.example.digitallegacy.exception.BadRequestException;
import com.example.digitallegacy.exception.ResourceNotFoundException;
import com.example.digitallegacy.repository.HeartbeatLogRepository;
import com.example.digitallegacy.repository.NomineeRelationshipRepository;
import com.example.digitallegacy.repository.UserRepository;
import com.example.digitallegacy.service.HeartbeatService;
import com.example.digitallegacy.service.AuditService;
import com.example.digitallegacy.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HeartbeatServiceImpl implements HeartbeatService {

    private final UserRepository userRepository;
    private final HeartbeatLogRepository heartbeatLogRepository;
    private final NomineeRelationshipRepository nomineeRelationshipRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public HeartbeatServiceImpl(UserRepository userRepository,
                                HeartbeatLogRepository heartbeatLogRepository,
                                NomineeRelationshipRepository nomineeRelationshipRepository,
                                AuditService auditService,
                                NotificationService notificationService) {
        this.userRepository = userRepository;
        this.heartbeatLogRepository = heartbeatLogRepository;
        this.nomineeRelationshipRepository = nomineeRelationshipRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public void triggerHeartbeat(String email, String ipAddress) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if ("DECEASED".equalsIgnoreCase(user.getStatus())) {
            throw new BadRequestException("Cannot trigger heartbeat for a deceased account");
        }

        boolean wasGracePeriod = "GRACE_PERIOD".equalsIgnoreCase(user.getStatus());

        user.setLastHeartbeat(LocalDateTime.now());
        user.setStatus("ACTIVE");
        userRepository.save(user);

        HeartbeatLog log = HeartbeatLog.builder()
                .user(user)
                .timestamp(LocalDateTime.now())
                .ipAddress(ipAddress)
                .status("SUCCESS")
                .build();
        heartbeatLogRepository.save(log);

        auditService.log(user.getRole(), user.getId(), "HEARTBEAT", "Heartbeat received. Account status set to ACTIVE.", ipAddress);

        if (wasGracePeriod) {
            notificationService.sendNotification(user, "Account Reactivated", "Your account has been reactivated. The nominee alerts have been canceled.", "HEARTBEAT_REACTIVATION");
            // Send cancel alert to approved nominees
            List<NomineeRelationship> relationships = nomineeRelationshipRepository.findByOwnerUser_Id(user.getId());
            for (NomineeRelationship rel : relationships) {
                if ("APPROVED".equalsIgnoreCase(rel.getStatus())) {
                    notificationService.sendNotification(rel.getNomineeUser(), "Account Reactivated: " + user.getFullName(), "The user has checked in. The grace period has ended.", "HEARTBEAT_REACTIVATION");
                }
            }
        }
    }

    @Override
    public List<HeartbeatLog> getHeartbeatLogs(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return heartbeatLogRepository.findByUserOrderByTimestampDesc(user);
    }

    @Override
    public List<HeartbeatLog> getHeartbeatLogsForUser(Long userId) {
        return heartbeatLogRepository.findByUser_IdOrderByTimestampDesc(userId);
    }

    @Override
    @Transactional
    public void checkAllUserHeartbeats() {
        List<User> activeUsers = userRepository.findByRole("ROLE_USER");
        LocalDateTime now = LocalDateTime.now();

        for (User user : activeUsers) {
            if ("DECEASED".equalsIgnoreCase(user.getStatus())) {
                continue;
            }

            LocalDateTime lastHeartbeat = user.getLastHeartbeat();
            if (lastHeartbeat == null) {
                continue;
            }

            int interval = user.getHeartbeatInterval();
            int grace = user.getGracePeriod();

            LocalDateTime graceStartBoundary = lastHeartbeat.plusDays(interval);
            LocalDateTime expirationBoundary = graceStartBoundary.plusDays(grace);

            if ("ACTIVE".equalsIgnoreCase(user.getStatus()) && now.isAfter(graceStartBoundary)) {
                // Transition to GRACE_PERIOD
                user.setStatus("GRACE_PERIOD");
                userRepository.save(user);

                auditService.log("SYSTEM", user.getId(), "HEARTBEAT_EXPIRED", "Heartbeat interval exceeded. Status changed to GRACE_PERIOD.", "127.0.0.1");

                // Notify User
                notificationService.sendNotification(user, "Action Required: Heartbeat Missed", "We missed your heartbeat! Your grace period has started. Please log in to reactivate.", "GRACE_PERIOD_STARTED");

                // Notify approved Nominees
                List<NomineeRelationship> relationships = nomineeRelationshipRepository.findByOwnerUser_Id(user.getId());
                for (NomineeRelationship rel : relationships) {
                    if ("APPROVED".equalsIgnoreCase(rel.getStatus())) {
                        notificationService.sendNotification(rel.getNomineeUser(), "Alert: Heartbeat Missed by " + user.getFullName(), "The user has missed their heartbeat. A grace period of " + grace + " days has started.", "GRACE_PERIOD_STARTED");
                    }
                }
            } else if ("GRACE_PERIOD".equalsIgnoreCase(user.getStatus()) && now.isAfter(expirationBoundary)) {
                // Transition to INACTIVE
                user.setStatus("INACTIVE");
                userRepository.save(user);

                auditService.log("SYSTEM", user.getId(), "GRACE_PERIOD_EXPIRED", "Grace period exceeded. Status changed to INACTIVE.", "127.0.0.1");

                // Notify approved Nominees that they can upload a death certificate
                List<NomineeRelationship> relationships = nomineeRelationshipRepository.findByOwnerUser_Id(user.getId());
                for (NomineeRelationship rel : relationships) {
                    if ("APPROVED".equalsIgnoreCase(rel.getStatus())) {
                        notificationService.sendNotification(rel.getNomineeUser(), "Action Needed: " + user.getFullName() + " Inactive", "The grace period for the user has expired. You can now initiate death verification by uploading a death certificate.", "DEATH_VERIFICATION_AVAILABLE");
                    }
                }
            }
        }
    }
}
