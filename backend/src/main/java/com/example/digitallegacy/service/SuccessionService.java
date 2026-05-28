package com.example.digitallegacy.service;

import com.example.digitallegacy.dto.DeathVerificationRequestResponse;
import com.example.digitallegacy.dto.VoteRequest;
import com.example.digitallegacy.dto.VoteResponse;
import com.example.digitallegacy.entity.SuccessionLog;
import com.example.digitallegacy.dto.SuccessionLogResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface SuccessionService {
    DeathVerificationRequestResponse submitDeathVerification(String nomineeEmail, Long deceasedUserId, MultipartFile deathCert, String ipAddress);
    DeathVerificationRequestResponse voteOnClaim(String nomineeEmail, Long requestId, VoteRequest voteRequest, String ipAddress);
    DeathVerificationRequestResponse approveClaim(Long requestId, String adminEmail, String ipAddress);
    DeathVerificationRequestResponse rejectClaim(Long requestId, String adminEmail, String ipAddress);
    List<DeathVerificationRequestResponse> getAllClaims();
    DeathVerificationRequestResponse getClaimById(Long claimId);
    List<VoteResponse> getVotesForClaim(Long claimId);
    List<SuccessionLogResponse> getSuccessionLogs();
}
