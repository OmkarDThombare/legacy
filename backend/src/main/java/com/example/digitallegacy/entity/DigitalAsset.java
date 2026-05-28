package com.example.digitallegacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "digital_assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DigitalAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Owner of the asset

    @Column(name = "asset_title", nullable = false)
    private String assetTitle;

    @Column(name = "asset_category", nullable = false)
    private String assetCategory;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "encrypted_sensitive_data", columnDefinition = "TEXT")
    private String encryptedSensitiveData;

    @Column(name = "action_type", nullable = false)
    private String actionType; // TRANSFER, DELETE

    @Column(name = "file_path")
    private String filePath; // Uploaded asset document path (if any)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nominee_relationship_id")
    private NomineeRelationship nomineeRelationship; // Assigned Nominee Relationship (nullable)

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
