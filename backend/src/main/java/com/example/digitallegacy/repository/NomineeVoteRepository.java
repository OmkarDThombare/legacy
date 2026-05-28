package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.NomineeVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NomineeVoteRepository extends JpaRepository<NomineeVote, Long> {
    List<NomineeVote> findBySuccessionClaim_Id(Long claimId);
    Optional<NomineeVote> findBySuccessionClaim_IdAndNomineeUser_Id(Long claimId, Long nomineeUserId);
}
