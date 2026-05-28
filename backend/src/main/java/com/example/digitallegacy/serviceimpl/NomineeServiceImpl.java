package com.example.digitallegacy.serviceimpl;

import com.example.digitallegacy.dto.NomineeRequestDTO;
import com.example.digitallegacy.dto.NomineeRequestResponse;
import com.example.digitallegacy.dto.NomineeResponse;
import com.example.digitallegacy.entity.NomineeRelationship;
import com.example.digitallegacy.entity.ApprovalWorkflow;
import com.example.digitallegacy.entity.User;
import com.example.digitallegacy.exception.BadRequestException;
import com.example.digitallegacy.exception.ResourceNotFoundException;
import com.example.digitallegacy.repository.NomineeRelationshipRepository;
import com.example.digitallegacy.repository.ApprovalWorkflowRepository;
import com.example.digitallegacy.repository.UserRepository;
import com.example.digitallegacy.service.NomineeService;
import com.example.digitallegacy.service.AuditService;
import com.example.digitallegacy.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NomineeServiceImpl implements NomineeService {

    private final UserRepository userRepository;
    private final NomineeRelationshipRepository nomineeRelationshipRepository;
    private final ApprovalWorkflowRepository approvalWorkflowRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public NomineeServiceImpl(UserRepository userRepository,
                              NomineeRelationshipRepository nomineeRelationshipRepository,
                              ApprovalWorkflowRepository approvalWorkflowRepository,
                              BCryptPasswordEncoder passwordEncoder,
                              AuditService auditService,
                              NotificationService notificationService) {
        this.userRepository = userRepository;
        this.nomineeRelationshipRepository = nomineeRelationshipRepository;
        this.approvalWorkflowRepository = approvalWorkflowRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public NomineeRequestResponse submitNomineeRequest(String userEmail, NomineeRequestDTO requestDTO, MultipartFile nocFile, String ipAddress) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Owner user not found"));

        if (requestDTO.getEmail().equalsIgnoreCase(userEmail)) {
            throw new BadRequestException("You cannot nominate yourself");
        }

        if (nocFile == null || nocFile.isEmpty()) {
            throw new BadRequestException("NOC document is required");
        }

        // Check if nominee user exists. If not, auto-create a nominee user account.
        User nomineeUser = userRepository.findByEmail(requestDTO.getEmail())
                .orElseGet(() -> {
                    User newUser = User.builder()
                            .email(requestDTO.getEmail())
                            .fullName(requestDTO.getNomineeName())
                            .phoneNumber(requestDTO.getPhone())
                            .password(passwordEncoder.encode("nominee123"))
                            .status("ACTIVE")
                            .role("ROLE_NOMINEE")
                            .heartbeatInterval(180)
                            .gracePeriod(30)
                            .lastHeartbeat(LocalDateTime.now())
                            .build();
                    return userRepository.save(newUser);
                });

        // Validate duplicates
        Optional<NomineeRelationship> existingOpt = nomineeRelationshipRepository.findByOwnerUser_IdAndNomineeUser_Email(owner.getId(), requestDTO.getEmail());
        if (existingOpt.isPresent()) {
            NomineeRelationship existing = existingOpt.get();
            if ("PENDING".equalsIgnoreCase(existing.getStatus()) || "APPROVED".equalsIgnoreCase(existing.getStatus())) {
                throw new BadRequestException("This nominee relationship already exists or is pending approval");
            }
        }

        // Handle file storage
        String fileName = System.currentTimeMillis() + "_" + nocFile.getOriginalFilename();
        String nocFilePath;
        try {
            Path uploadPath = Paths.get(uploadDir + "/noc");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Path targetPath = uploadPath.resolve(fileName);
            Files.copy(nocFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            nocFilePath = "/uploads/noc/" + fileName;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store NOC file: " + e.getMessage());
        }

        NomineeRelationship relationship = existingOpt.orElseGet(() -> NomineeRelationship.builder()
                .ownerUser(owner)
                .nomineeUser(nomineeUser)
                .build());

        relationship.setRelationshipType(requestDTO.getRelationshipType());
        relationship.setNocFilePath(nocFilePath);
        relationship.setStatus("PENDING");
        relationship.setRemarks(null);
        relationship.setCreatedAt(LocalDateTime.now());
        relationship.setUpdatedAt(LocalDateTime.now());

        NomineeRelationship saved = nomineeRelationshipRepository.save(relationship);

        // Record workflow log
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .entityType("NOMINEE_RELATIONSHIP")
                .entityId(saved.getId())
                .status("PENDING")
                .actionBy(owner.getEmail())
                .remarks("Submitted request to add nominee: " + nomineeUser.getFullName())
                .timestamp(LocalDateTime.now())
                .build();
        approvalWorkflowRepository.save(workflow);

        auditService.log(owner.getRole(), owner.getId(), "NOMINEE_REQUEST_SUBMIT",
                "Submitted request to add nominee: " + nomineeUser.getFullName(), ipAddress);

        // Notify Admin
        List<User> admins = userRepository.findByRole("ROLE_ADMIN");
        for (User admin : admins) {
            notificationService.sendNotification(admin, "New Nominee Request Submitted",
                    "User " + owner.getFullName() + " submitted a nominee request for " + nomineeUser.getFullName(), "NOMINEE_REQUEST_SUBMITTED");
        }

        return mapToRequestResponse(saved);
    }

    @Override
    public List<NomineeRequestResponse> getUserNomineeRequests(String userEmail) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return nomineeRelationshipRepository.findByOwnerUser_Id(owner.getId()).stream()
                .map(this::mapToRequestResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<NomineeRequestResponse> getAllNomineeRequests() {
        return nomineeRelationshipRepository.findAll().stream()
                .map(this::mapToRequestResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NomineeRequestResponse approveNomineeRequest(Long requestId, String adminEmail, String ipAddress) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        NomineeRelationship relationship = nomineeRelationshipRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Nominee relationship not found"));

        if (!"PENDING".equalsIgnoreCase(relationship.getStatus())) {
            throw new BadRequestException("Request is already processed");
        }

        relationship.setStatus("APPROVED");
        relationship.setUpdatedAt(LocalDateTime.now());
        nomineeRelationshipRepository.save(relationship);

        // Record workflow log
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .entityType("NOMINEE_RELATIONSHIP")
                .entityId(relationship.getId())
                .status("APPROVED")
                .actionBy(admin.getEmail())
                .remarks("Approved nominee request by administrator")
                .timestamp(LocalDateTime.now())
                .build();
        approvalWorkflowRepository.save(workflow);

        auditService.log("ADMIN", admin.getId(), "NOMINEE_REQUEST_APPROVE",
                "Approved nominee relationship ID " + requestId + " for owner " + relationship.getOwnerUser().getFullName(), ipAddress);

        // Notify Owner
        notificationService.sendNotification(relationship.getOwnerUser(), "Nominee Approved",
                "Your nominee request for " + relationship.getNomineeUser().getFullName() + " has been approved.", "NOMINEE_APPROVED");

        // Notify Nominee
        notificationService.sendNotification(relationship.getNomineeUser(), "Nomination Approved",
                "You have been approved as a nominee for " + relationship.getOwnerUser().getFullName(), "NOMINEE_APPROVED");

        return mapToRequestResponse(relationship);
    }

    @Override
    @Transactional
    public NomineeRequestResponse rejectNomineeRequest(Long requestId, String remarks, String adminEmail, String ipAddress) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

        NomineeRelationship relationship = nomineeRelationshipRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Nominee relationship not found"));

        if (!"PENDING".equalsIgnoreCase(relationship.getStatus())) {
            throw new BadRequestException("Request is already processed");
        }

        relationship.setStatus("REJECTED");
        relationship.setRemarks(remarks);
        relationship.setUpdatedAt(LocalDateTime.now());
        nomineeRelationshipRepository.save(relationship);

        // Record workflow log
        ApprovalWorkflow workflow = ApprovalWorkflow.builder()
                .entityType("NOMINEE_RELATIONSHIP")
                .entityId(relationship.getId())
                .status("REJECTED")
                .actionBy(admin.getEmail())
                .remarks("Rejected nominee request. Reason: " + remarks)
                .timestamp(LocalDateTime.now())
                .build();
        approvalWorkflowRepository.save(workflow);

        auditService.log("ADMIN", admin.getId(), "NOMINEE_REQUEST_REJECT",
                "Rejected nominee relationship ID " + requestId + " with remarks: " + remarks, ipAddress);

        // Notify Owner
        notificationService.sendNotification(relationship.getOwnerUser(), "Nominee Rejected",
                "Your nominee request for " + relationship.getNomineeUser().getFullName() + " has been rejected. Reason: " + remarks, "NOMINEE_REJECTED");

        return mapToRequestResponse(relationship);
    }

    @Override
    public List<NomineeResponse> getApprovedNominees(String userEmail) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return nomineeRelationshipRepository.findByOwnerUser_Id(owner.getId()).stream()
                .filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus()))
                .map(this::mapToNomineeResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<NomineeResponse> getApprovedNomineesForUser(Long userId) {
        return nomineeRelationshipRepository.findByOwnerUser_Id(userId).stream()
                .filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus()))
                .map(this::mapToNomineeResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<NomineeResponse> getNominationsForNominee(String nomineeEmail) {
        return nomineeRelationshipRepository.findByNomineeUser_EmailAndStatus(nomineeEmail, "APPROVED").stream()
                .map(this::mapToNomineeResponse)
                .collect(Collectors.toList());
    }

    private NomineeRequestResponse mapToRequestResponse(NomineeRelationship rel) {
        return NomineeRequestResponse.builder()
                .id(rel.getId())
                .userId(rel.getOwnerUser().getId())
                .userFullName(rel.getOwnerUser().getFullName())
                .userEmail(rel.getOwnerUser().getEmail())
                .nomineeName(rel.getNomineeUser().getFullName())
                .email(rel.getNomineeUser().getEmail())
                .phone(rel.getNomineeUser().getPhoneNumber())
                .relationshipType(rel.getRelationshipType())
                .nocFilePath(rel.getNocFilePath())
                .status(rel.getStatus())
                .remarks(rel.getRemarks())
                .createdAt(rel.getCreatedAt())
                .updatedAt(rel.getUpdatedAt())
                .build();
    }

    private NomineeResponse mapToNomineeResponse(NomineeRelationship rel) {
        return NomineeResponse.builder()
                .id(rel.getId())
                .userId(rel.getOwnerUser().getId())
                .userEmail(rel.getOwnerUser().getEmail())
                .nomineeName(rel.getNomineeUser().getFullName())
                .email(rel.getNomineeUser().getEmail())
                .phone(rel.getNomineeUser().getPhoneNumber())
                .relationshipType(rel.getRelationshipType())
                .nomineeStatus(rel.getStatus())
                .build();
    }
}
