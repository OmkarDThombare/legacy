package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.NomineeRelationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NomineeRelationshipRepository extends JpaRepository<NomineeRelationship, Long> {
    List<NomineeRelationship> findByOwnerUser_Id(Long ownerUserId);
    List<NomineeRelationship> findByNomineeUser_Id(Long nomineeUserId);
    List<NomineeRelationship> findByNomineeUser_Email(String nomineeEmail);
    List<NomineeRelationship> findByNomineeUser_EmailAndStatus(String nomineeEmail, String status);
    Optional<NomineeRelationship> findByOwnerUser_IdAndNomineeUser_Email(Long ownerUserId, String nomineeEmail);
    List<NomineeRelationship> findByStatus(String status);
}
