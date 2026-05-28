package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.SuccessionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SuccessionLogRepository extends JpaRepository<SuccessionLog, Long> {
    List<SuccessionLog> findByUser_Id(Long userId);
    List<SuccessionLog> findBySuccessionClaim_Id(Long claimId);
}
