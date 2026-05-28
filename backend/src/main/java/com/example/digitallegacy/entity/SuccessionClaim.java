package com.example.digitallegacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "succession_claims")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuccessionClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deceased_user_id", nullable = false)
    private User deceasedUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claimant_nominee_id", nullable = false)
    private User claimantNominee;

    @Column(name = "death_certificate_path", nullable = false)
    private String deathCertificatePath;

    @Column(nullable = false)
    private String status; // PENDING, APPROVED, REJECTED

    @Column(name = "voting_status", nullable = false)
    private String votingStatus; // VOTING, PASSED, FAILED

    @OneToMany(mappedBy = "successionClaim", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<NomineeVote> votes = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
