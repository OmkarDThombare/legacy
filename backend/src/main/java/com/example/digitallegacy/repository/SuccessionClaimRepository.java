package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.SuccessionClaim;
import com.example.digitallegacy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SuccessionClaimRepository extends JpaRepository<SuccessionClaim, Long> {
    Optional<SuccessionClaim> findByDeceasedUser_Id(Long deceasedUserId);
    Optional<SuccessionClaim> findByDeceasedUser_IdAndStatus(Long deceasedUserId, String status);
    Optional<SuccessionClaim> findByDeceasedUser(User deceasedUser);
}
