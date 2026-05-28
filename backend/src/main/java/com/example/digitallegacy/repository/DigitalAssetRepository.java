package com.example.digitallegacy.repository;

import com.example.digitallegacy.entity.DigitalAsset;
import com.example.digitallegacy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DigitalAssetRepository extends JpaRepository<DigitalAsset, Long> {
    List<DigitalAsset> findByUser(User user);
    List<DigitalAsset> findByUser_Id(Long userId);
    List<DigitalAsset> findByNomineeRelationship_Id(Long nomineeRelationshipId);
}
