package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.HeartbeatLog;
import com.example.digitallegacy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HeartbeatLogRepository extends JpaRepository<HeartbeatLog, Long> {
    List<HeartbeatLog> findByUserOrderByTimestampDesc(User user);
    List<HeartbeatLog> findByUser_IdOrderByTimestampDesc(Long userId);
}
