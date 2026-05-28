package com.example.digitallegacy.controller;

import com.example.digitallegacy.dto.DeathVerificationRequestResponse;
import com.example.digitallegacy.dto.VoteRequest;
import com.example.digitallegacy.dto.VoteResponse;
import com.example.digitallegacy.dto.SuccessionLogResponse;
import com.example.digitallegacy.service.SuccessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/succession")
public class SuccessionController {

    private final SuccessionService successionService;

    public SuccessionController(SuccessionService successionService) {
        this.successionService = successionService;
    }

    @PostMapping(value = "/claim", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ROLE_NOMINEE', 'ROLE_USER')")
    public ResponseEntity<DeathVerificationRequestResponse> submitClaim(
            @RequestParam("deceasedUserId") Long deceasedUserId,
            @RequestPart("deathCert") MultipartFile deathCert,
            Principal principal,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(successionService.submitDeathVerification(principal.getName(), deceasedUserId, deathCert, ip));
    }

    @PostMapping("/claims/{requestId}/vote")
    @PreAuthorize("hasAnyRole('ROLE_NOMINEE', 'ROLE_USER')")
    public ResponseEntity<DeathVerificationRequestResponse> vote(
            @PathVariable Long requestId,
            @Valid @RequestBody VoteRequest voteRequest,
            Principal principal,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(successionService.voteOnClaim(principal.getName(), requestId, voteRequest, ip));
    }

    @PostMapping("/claims/{requestId}/approve")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<DeathVerificationRequestResponse> approveClaim(
            @PathVariable Long requestId,
            Principal principal,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(successionService.approveClaim(requestId, principal.getName(), ip));
    }

    @PostMapping("/claims/{requestId}/reject")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<DeathVerificationRequestResponse> rejectClaim(
            @PathVariable Long requestId,
            Principal principal,
            HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(successionService.rejectClaim(requestId, principal.getName(), ip));
    }

    @GetMapping("/claims")
    public ResponseEntity<List<DeathVerificationRequestResponse>> getAllClaims() {
        return ResponseEntity.ok(successionService.getAllClaims());
    }

    @GetMapping("/claims/{claimId}")
    public ResponseEntity<DeathVerificationRequestResponse> getClaim(@PathVariable Long claimId) {
        return ResponseEntity.ok(successionService.getClaimById(claimId));
    }

    @GetMapping("/claims/{claimId}/votes")
    public ResponseEntity<List<VoteResponse>> getVotes(@PathVariable Long claimId) {
        return ResponseEntity.ok(successionService.getVotesForClaim(claimId));
    }

    @GetMapping("/logs")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<SuccessionLogResponse>> getSuccessionHistory() {
        return ResponseEntity.ok(successionService.getSuccessionLogs());
    }
}
