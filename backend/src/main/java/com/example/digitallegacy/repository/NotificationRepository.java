package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipient_IdOrderByTimestampDesc(Long recipientId);
    List<Notification> findByRecipient_IdAndIsReadOrderByTimestampDesc(Long recipientId, boolean isRead);
}
