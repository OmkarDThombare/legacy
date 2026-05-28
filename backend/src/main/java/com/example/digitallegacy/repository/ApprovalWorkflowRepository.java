package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.ApprovalWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, Long> {
    List<ApprovalWorkflow> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, Long entityId);
}
