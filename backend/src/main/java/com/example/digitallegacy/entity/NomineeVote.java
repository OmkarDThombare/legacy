package com.example.digitallegacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "nominee_votes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NomineeVote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private SuccessionClaim successionClaim;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nominee_user_id", nullable = false)
    private User nomineeUser; // The nominee who cast this vote

    @Column(nullable = false)
    private String vote; // APPROVE, REJECT

    private String comments;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
