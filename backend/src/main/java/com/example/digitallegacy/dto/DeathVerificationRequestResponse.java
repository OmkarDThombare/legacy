package com.example.digitallegacy.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeathVerificationRequestResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userFullName;
    private Long nomineeUserId;
    private String nomineeEmail;
    private String nomineeFullName;
    private String deathCertificatePath;
    private String status;
    private String votingStatus;
    private List<VoteResponse> votes;
    private int totalNominees;
    private int approvedVotes;
    private int rejectedVotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
