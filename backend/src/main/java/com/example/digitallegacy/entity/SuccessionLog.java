package com.example.digitallegacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "succession")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuccessionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private SuccessionClaim successionClaim;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // Deceased user

    @Column(name = "asset_id", nullable = false)
    private Long assetId;

    @Column(name = "asset_title", nullable = false)
    private String assetTitle;

    @Column(name = "nominee_id")
    private Long nomineeId; // Assigned nominee id (if any)

    @Column(name = "nominee_name")
    private String nomineeName; // Assigned nominee name (if any)

    @Column(name = "action_taken", nullable = false)
    private String actionTaken; // TRANSFERRED, DELETED

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String status; // COMPLETED, FAILED
}
