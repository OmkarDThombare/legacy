package com.example.digitallegacy.serviceimpl;

import com.example.digitallegacy.dto.DeathVerificationRequestResponse;
import com.example.digitallegacy.dto.VoteRequest;
import com.example.digitallegacy.dto.VoteResponse;
import com.example.digitallegacy.dto.SuccessionLogResponse;
import com.example.digitallegacy.entity.*;
import com.example.digitallegacy.exception.BadRequestException;
import com.example.digitallegacy.exception.ResourceNotFoundException;
import com.example.digitallegacy.repository.*;
import com.example.digitallegacy.service.SuccessionService;
import com.example.digitallegacy.service.AuditService;
import com.example.digitallegacy.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SuccessionServiceImpl implements SuccessionService {

    private final UserRepository userRepository;
    private final NomineeRelationshipRepository nomineeRelationshipRepository;
    private final DigitalAssetRepository digitalAssetRepository;
    private final SuccessionClaimRepository successionClaimRepository;
    private final NomineeVoteRepository nomineeVoteRepository;
    private final SuccessionLogRepository successionLogRepository;
    private final ApprovalWorkflowRepository approvalWorkflowRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public SuccessionServiceImpl(UserRepository userRepository,
                                 NomineeRelationshipRepository nomineeRelationshipRepository,
                                 DigitalAssetRepository digitalAssetRepository,
                                 SuccessionClaimRepository successionClaimRepository,
                                 NomineeVoteRepository nomineeVoteRepository,
                                 SuccessionLogRepository successionLogRepository,
                                 ApprovalWorkflowRepository approvalWorkflowRepository,
                                 AuditService auditService,
                                 NotificationService notificationService) {
        this.userRepository = userRepository;
        this.nomineeRelationshipRepository = nomineeRelationshipRepository;
        this.digitalAssetRepository = digitalAssetRepository;
        this.successionClaimRepository = successionClaimRepository;
        this.nomineeVoteRepository = nomineeVoteRepository;
        this.successionLogRepository = successionLogRepository;
        this.approvalWorkflowRepository = approvalWorkflowRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public DeathVerificationRequestResponse submitDeathVerification(String nomineeEmail, Long deceasedUserId, MultipartFile deathCert, String ipAddress) {
        User nomineeUser = userRepository.findByEmail(nomineeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Nominee user not found"));

        User deceased = userRepository.findById(deceasedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Deceased user not found"));

        // Enforce claim eligibility: user heartbeat must be expired and grace period exceeded (user status must be INACTIVE)
        if (!"INACTIVE".equalsIgnoreCase(deceased.getStatus())) {
            throw new BadRequestException("Claim cannot be initiated. The user's heartbeat must be expired and the grace period exceeded (user status must be INACTIVE).");
        }

        // Verify that this nominee is approved for the deceased user
        Optional<NomineeRelationship> relationshipOpt = nomineeRelationshipRepository.findByOwnerUser_IdAndNomineeUser_Email(deceased.getId(), nomineeEmail);
        if (relationshipOpt.isEmpty() || !"APPROVED".equalsIgnoreCase(relationshipOpt.get().getStatus())) {
            throw new BadRequestException("You are not an approved nominee for this user");
        }

        // Check if request already exists
        Optional<SuccessionClaim> existing = successionClaimRepository.findByDeceasedUser(deceased);
        if (existing.isPresent()) {
            throw new BadRequestException("A death claim has already been submitted for this user");
        }

        if (deathCert == null || deathCert.isEmpty()) {
            throw new BadRequestException("Death certificate document is required");
        }

        // Handle file storage
        String fileName = System.currentTimeMillis() + "_" + deathCert.getOriginalFilename();
        String fileLoc = "/uploads/death_certs/" + fileName;
        try {
            Path uploadPath = Paths.get(uploadDir + "/death_certs");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Path targetPath = uploadPath.resolve(fileName);
            Files.copy(deathCert.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BadRequestException("Failed to store death certificate file: " + e.getMessage());
        }

        SuccessionClaim claim = SuccessionClaim.builder()
                .deceasedUser(deceased)
                .claimantNominee(nomineeUser)
                .deathCertificatePath(fileLoc)
                .status("PENDING")
                .votingStatus("VOTING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        SuccessionClaim saved = successionClaimRepository.save(claim);

        // Nominee who submitted automatically votes APPROVE
        NomineeVote firstVote = NomineeVote.builder()
                .successionClaim(saved)
                .nomineeUser(nomineeUser)
                .vote("APPROVE")
                .comments("Claim submitted")
                .timestamp(LocalDateTime.now())
                .build();
        nomineeVoteRepository.save(firstVote);

        // Log Approval Workflow
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .entityType("SUCCESSION_CLAIM")
                .entityId(saved.getId())
                .status("PENDING")
                .actionBy(nomineeUser.getEmail())
                .remarks("Claim submitted by nominee: " + nomineeUser.getFullName())
                .timestamp(LocalDateTime.now())
                .build();
        approvalWorkflowRepository.save(workflow);

        auditService.log("NOMINEE", nomineeUser.getId(), "DEATH_CLAIM_SUBMIT",
                "Submitted death verification claim for user " + deceased.getFullName(), ipAddress);

        // Notify other nominees
        List<NomineeRelationship> approvedRelationships = nomineeRelationshipRepository.findByOwnerUser_Id(deceased.getId()).stream()
                .filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());

        for (NomineeRelationship rel : approvedRelationships) {
            if (!rel.getNomineeUser().getEmail().equalsIgnoreCase(nomineeEmail)) {
                notificationService.sendNotification(rel.getNomineeUser(), "Death Claim Submitted: " + deceased.getFullName(),
                        "A death claims request has been submitted. Please cast your vote on the dashboard.", "VOTING_REQUEST");
            }
        }

        // Notify admin
        List<User> admins = userRepository.findByRole("ROLE_ADMIN");
        for (User admin : admins) {
            notificationService.sendNotification(admin, "New Death Claim Request",
                    "Nominee " + nomineeUser.getFullName() + " submitted a death claim for user " + deceased.getFullName(), "DEATH_VERIFICATION_SUBMITTED");
        }

        return getClaimById(saved.getId());
    }

    @Override
    @Transactional
    public DeathVerificationRequestResponse voteOnClaim(String nomineeEmail, Long requestId, VoteRequest voteRequest, String ipAddress) {
        User nomineeUser = userRepository.findByEmail(nomineeEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Nominee user not found"));

        SuccessionClaim claim = successionClaimRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Death claim request not found"));

        if (!"PENDING".equalsIgnoreCase(claim.getStatus())) {
            throw new BadRequestException("Request has already been processed by administrator");
        }

        // Verify if nominee is approved for deceased user
        Optional<NomineeRelationship> relationshipOpt = nomineeRelationshipRepository.findByOwnerUser_IdAndNomineeUser_Email(claim.getDeceasedUser().getId(), nomineeEmail);
        if (relationshipOpt.isEmpty() || !"APPROVED".equalsIgnoreCase(relationshipOpt.get().getStatus())) {
            throw new BadRequestException("You are not an approved nominee for this user");
        }

        // Verify nominee hasn't voted yet
        Optional<NomineeVote> existingVote = nomineeVoteRepository.findBySuccessionClaim_IdAndNomineeUser_Id(requestId, nomineeUser.getId());
        if (existingVote.isPresent()) {
            throw new BadRequestException("You have already voted on this claim");
        }

        NomineeVote voteObj = NomineeVote.builder()
                .successionClaim(claim)
                .nomineeUser(nomineeUser)
                .vote(voteRequest.getVote().toUpperCase())
                .comments(voteRequest.getComments())
                .timestamp(LocalDateTime.now())
                .build();
        nomineeVoteRepository.save(voteObj);

        auditService.log("NOMINEE", nomineeUser.getId(), "DEATH_CLAIM_VOTE",
                "Voted " + voteRequest.getVote() + " on death claim of " + claim.getDeceasedUser().getFullName(), ipAddress);

        // Update voting status based on 2/3 majority requirement
        List<NomineeVote> allVotes = nomineeVoteRepository.findBySuccessionClaim_Id(claim.getId());
        long approvedCount = allVotes.stream().filter(v -> "APPROVE".equalsIgnoreCase(v.getVote())).count();
        long rejectedCount = allVotes.stream().filter(v -> "REJECT".equalsIgnoreCase(v.getVote())).count();

        List<NomineeRelationship> approvedRelationships = nomineeRelationshipRepository.findByOwnerUser_Id(claim.getDeceasedUser().getId()).stream()
                .filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());
        int totalNomineesCount = approvedRelationships.size();

        double threshold = (2.0 / 3.0) * totalNomineesCount;
        boolean isPassed = approvedCount >= threshold;
        boolean isFailed = (totalNomineesCount - rejectedCount) < threshold;

        if (isPassed) {
            claim.setVotingStatus("PASSED");
        } else if (isFailed) {
            claim.setVotingStatus("FAILED");
        } else {
            claim.setVotingStatus("VOTING");
        }

        claim.setUpdatedAt(LocalDateTime.now());
        successionClaimRepository.save(claim);

        return getClaimById(claim.getId());
    }

    @Override
    @Transactional
    public DeathVerificationRequestResponse approveClaim(Long requestId, String adminEmail, String ipAddress) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        SuccessionClaim claim = successionClaimRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (!"PENDING".equalsIgnoreCase(claim.getStatus())) {
            throw new BadRequestException("Request is already processed");
        }

        // Apply admin approval
        claim.setStatus("APPROVED");
        claim.setVotingStatus("PASSED"); // Admin overrides/completes
        claim.setUpdatedAt(LocalDateTime.now());
        successionClaimRepository.save(claim);

        // Deceased user status
        User deceased = claim.getDeceasedUser();
        deceased.setStatus("DECEASED");
        userRepository.save(deceased);

        // Record Workflow Log
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .entityType("SUCCESSION_CLAIM")
                .entityId(claim.getId())
                .status("APPROVED")
                .actionBy(admin.getEmail())
                .remarks("Approved and executed claim by administrator")
                .timestamp(LocalDateTime.now())
                .build();
        approvalWorkflowRepository.save(workflow);

        // Execute Succession Workflow
        List<DigitalAsset> assets = digitalAssetRepository.findByUser_Id(deceased.getId());
        for (DigitalAsset asset : assets) {
            SuccessionLog.SuccessionLogBuilder logBuilder = SuccessionLog.builder()
                    .successionClaim(claim)
                    .user(deceased)
                    .assetId(asset.getId())
                    .assetTitle(asset.getAssetTitle())
                    .timestamp(LocalDateTime.now());

            if ("TRANSFER".equalsIgnoreCase(asset.getActionType())) {
                logBuilder.actionTaken("TRANSFERRED");
                if (asset.getNomineeRelationship() != null) {
                    NomineeRelationship rel = asset.getNomineeRelationship();
                    logBuilder.nomineeId(rel.getId());
                    logBuilder.nomineeName(rel.getNomineeUser().getFullName());

                    // Notify assigned nominee
                    notificationService.sendNotification(rel.getNomineeUser(), "Asset Inherited: " + asset.getAssetTitle(),
                            "You have inherited the asset '" + asset.getAssetTitle() + "' from " + deceased.getFullName() + ". Credentials are now available in your dashboard.", "SUCCESSION_COMPLETED");
                }
                logBuilder.status("COMPLETED");
                successionLogRepository.save(logBuilder.build());
            } else if ("DELETE".equalsIgnoreCase(asset.getActionType())) {
                logBuilder.actionTaken("DELETED");
                logBuilder.status("COMPLETED");
                successionLogRepository.save(logBuilder.build());

                // Delete local file if exists
                if (asset.getFilePath() != null) {
                    try {
                        Path path = Paths.get(uploadDir).resolve(asset.getFilePath().replace("/uploads/", ""));
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {}
                }
                // Delete from DB
                digitalAssetRepository.delete(asset);
            }
        }

        auditService.log("ADMIN", admin.getId(), "DEATH_CLAIM_APPROVE",
                "Approved death verification claim and executed succession logs for user " + deceased.getFullName(), ipAddress);

        return getClaimById(requestId);
    }

    @Override
    @Transactional
    public DeathVerificationRequestResponse rejectClaim(Long requestId, String adminEmail, String ipAddress) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        SuccessionClaim claim = successionClaimRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (!"PENDING".equalsIgnoreCase(claim.getStatus())) {
            throw new BadRequestException("Request is already processed");
        }

        claim.setStatus("REJECTED");
        claim.setVotingStatus("FAILED");
        claim.setUpdatedAt(LocalDateTime.now());
        successionClaimRepository.save(claim);

        // Reset user status back to INACTIVE
        User user = claim.getDeceasedUser();
        user.setStatus("INACTIVE");
        userRepository.save(user);

        // Record Workflow Log
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .entityType("SUCCESSION_CLAIM")
                .entityId(claim.getId())
                .status("REJECTED")
                .actionBy(admin.getEmail())
                .remarks("Rejected succession claim by administrator")
                .timestamp(LocalDateTime.now())
                .build();
        approvalWorkflowRepository.save(workflow);

        auditService.log("ADMIN", admin.getId(), "DEATH_CLAIM_REJECT",
                "Rejected death verification claim of user " + user.getFullName(), ipAddress);

        // Notify claimant nominee
        notificationService.sendNotification(claim.getClaimantNominee(), "Death Claim Rejected",
                "Your death verification claim for " + user.getFullName() + " has been rejected by administrator.", "DEATH_VERIFICATION_REJECTED");

        return getClaimById(requestId);
    }

    @Override
    public List<DeathVerificationRequestResponse> getAllClaims() {
        return successionClaimRepository.findAll().stream()
                .map(this::mapToRequestResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DeathVerificationRequestResponse getClaimById(Long claimId) {
        SuccessionClaim claim = successionClaimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim request not found"));
        return mapToRequestResponse(claim);
    }

    @Override
    public List<VoteResponse> getVotesForClaim(Long claimId) {
        return nomineeVoteRepository.findBySuccessionClaim_Id(claimId).stream()
                .map(this::mapToVoteResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SuccessionLogResponse> getSuccessionLogs() {
        return successionLogRepository.findAll().stream()
                .map(log -> {
                    String nomineeStr = log.getNomineeName() != null ? " to nominee " + log.getNomineeName() : "";
                    String remarks = "Asset '" + log.getAssetTitle() + "' was " + log.getActionTaken().toLowerCase() + nomineeStr + " (Status: " + log.getStatus() + ").";
                    return SuccessionLogResponse.builder()
                            .id(log.getId())
                            .deceasedUserEmail(log.getUser() != null ? log.getUser().getEmail() : "N/A")
                            .executedByAdminEmail("admin@legacy.com")
                            .timestamp(log.getTimestamp())
                            .remarks(remarks)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private DeathVerificationRequestResponse mapToRequestResponse(SuccessionClaim req) {
        List<NomineeVote> votes = nomineeVoteRepository.findBySuccessionClaim_Id(req.getId());
        List<VoteResponse> voteResponses = votes.stream()
                .map(this::mapToVoteResponse)
                .collect(Collectors.toList());

        List<NomineeRelationship> approvedRelationships = nomineeRelationshipRepository.findByOwnerUser_Id(req.getDeceasedUser().getId()).stream()
                .filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());

        long approvedCount = votes.stream().filter(v -> "APPROVE".equalsIgnoreCase(v.getVote())).count();
        long rejectedCount = votes.stream().filter(v -> "REJECT".equalsIgnoreCase(v.getVote())).count();

        return DeathVerificationRequestResponse.builder()
                .id(req.getId())
                .userId(req.getDeceasedUser().getId())
                .userEmail(req.getDeceasedUser().getEmail())
                .userFullName(req.getDeceasedUser().getFullName())
                .nomineeUserId(req.getClaimantNominee().getId())
                .nomineeEmail(req.getClaimantNominee().getEmail())
                .nomineeFullName(req.getClaimantNominee().getFullName())
                .deathCertificatePath(req.getDeathCertificatePath())
                .status(req.getStatus())
                .votingStatus(req.getVotingStatus())
                .votes(voteResponses)
                .totalNominees(approvedRelationships.size())
                .approvedVotes((int) approvedCount)
                .rejectedVotes((int) rejectedCount)
                .createdAt(req.getCreatedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }

    private VoteResponse mapToVoteResponse(NomineeVote vote) {
        return VoteResponse.builder()
                .id(vote.getId())
                .nomineeUserId(vote.getNomineeUser().getId())
                .nomineeEmail(vote.getNomineeUser().getEmail())
                .nomineeFullName(vote.getNomineeUser().getFullName())
                .vote(vote.getVote())
                .comments(vote.getComments())
                .timestamp(vote.getTimestamp())
                .build();
    }
}
