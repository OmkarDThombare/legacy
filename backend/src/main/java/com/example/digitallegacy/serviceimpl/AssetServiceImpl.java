package com.example.digitallegacy.serviceimpl;

import com.example.digitallegacy.dto.AssetRequest;
import com.example.digitallegacy.dto.AssetResponse;
import com.example.digitallegacy.entity.DigitalAsset;
import com.example.digitallegacy.entity.NomineeRelationship;
import com.example.digitallegacy.entity.User;
import com.example.digitallegacy.exception.BadRequestException;
import com.example.digitallegacy.exception.ResourceNotFoundException;
import com.example.digitallegacy.repository.DigitalAssetRepository;
import com.example.digitallegacy.repository.NomineeRelationshipRepository;
import com.example.digitallegacy.repository.UserRepository;
import com.example.digitallegacy.repository.SuccessionClaimRepository;
import com.example.digitallegacy.service.AssetService;
import com.example.digitallegacy.service.AuditService;
import com.example.digitallegacy.util.EncryptionUtil;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssetServiceImpl implements AssetService {

    private final UserRepository userRepository;
    private final NomineeRelationshipRepository nomineeRelationshipRepository;
    private final DigitalAssetRepository digitalAssetRepository;
    private final SuccessionClaimRepository successionClaimRepository;
    private final AuditService auditService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public AssetServiceImpl(UserRepository userRepository,
                            NomineeRelationshipRepository nomineeRelationshipRepository,
                            DigitalAssetRepository digitalAssetRepository,
                            SuccessionClaimRepository successionClaimRepository,
                            AuditService auditService) {
        this.userRepository = userRepository;
        this.nomineeRelationshipRepository = nomineeRelationshipRepository;
        this.digitalAssetRepository = digitalAssetRepository;
        this.successionClaimRepository = successionClaimRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public AssetResponse createAsset(String userEmail, AssetRequest request, MultipartFile assetFile, String ipAddress) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        NomineeRelationship nomineeRelationship = null;
        if (request.getNomineeId() != null) {
            nomineeRelationship = nomineeRelationshipRepository.findById(request.getNomineeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Nominee relationship not found"));
            if (!nomineeRelationship.getOwnerUser().getId().equals(user.getId())) {
                throw new BadRequestException("Selected nominee relationship does not belong to this user");
            }
            if (!"APPROVED".equalsIgnoreCase(nomineeRelationship.getStatus())) {
                throw new BadRequestException("Selected nominee is not approved yet");
            }
        }

        String filePath = null;
        if (assetFile != null && !assetFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + assetFile.getOriginalFilename();
            try {
                Path uploadPath = Paths.get(uploadDir + "/assets");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path targetPath = uploadPath.resolve(fileName);
                Files.copy(assetFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                filePath = "/uploads/assets/" + fileName;
            } catch (IOException e) {
                throw new BadRequestException("Failed to store asset file: " + e.getMessage());
            }
        }

        String encryptedData = EncryptionUtil.encrypt(request.getSensitiveData());

        DigitalAsset asset = DigitalAsset.builder()
                .user(user)
                .assetTitle(request.getAssetTitle())
                .assetCategory(request.getAssetCategory())
                .description(request.getDescription())
                .encryptedSensitiveData(encryptedData)
                .actionType(request.getActionType().toUpperCase())
                .nomineeRelationship(nomineeRelationship)
                .filePath(filePath)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        DigitalAsset saved = digitalAssetRepository.save(asset);

        auditService.log(user.getRole(), user.getId(), "ASSET_CREATE",
                "Created asset: " + asset.getAssetTitle() + " (" + asset.getAssetCategory() + ")", ipAddress);

        return mapToAssetResponse(saved, true);
    }

    @Override
    @Transactional
    public AssetResponse updateAsset(Long assetId, String userEmail, AssetRequest request, MultipartFile assetFile, String ipAddress) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        DigitalAsset asset = digitalAssetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found"));

        if (!asset.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this asset");
        }

        NomineeRelationship nomineeRelationship = null;
        if (request.getNomineeId() != null) {
            nomineeRelationship = nomineeRelationshipRepository.findById(request.getNomineeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Nominee relationship not found"));
            if (!nomineeRelationship.getOwnerUser().getId().equals(user.getId())) {
                throw new BadRequestException("Selected nominee relationship does not belong to this user");
            }
            if (!"APPROVED".equalsIgnoreCase(nomineeRelationship.getStatus())) {
                throw new BadRequestException("Selected nominee is not approved yet");
            }
        }

        if (assetFile != null && !assetFile.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + assetFile.getOriginalFilename();
            try {
                Path uploadPath = Paths.get(uploadDir + "/assets");
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Path targetPath = uploadPath.resolve(fileName);
                Files.copy(assetFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                asset.setFilePath("/uploads/assets/" + fileName);
            } catch (IOException e) {
                throw new BadRequestException("Failed to store asset file: " + e.getMessage());
            }
        }

        asset.setAssetTitle(request.getAssetTitle());
        asset.setAssetCategory(request.getAssetCategory());
        asset.setDescription(request.getDescription());
        asset.setEncryptedSensitiveData(EncryptionUtil.encrypt(request.getSensitiveData()));
        asset.setActionType(request.getActionType().toUpperCase());
        asset.setNomineeRelationship(nomineeRelationship);
        asset.setUpdatedAt(LocalDateTime.now());

        DigitalAsset saved = digitalAssetRepository.save(asset);

        auditService.log(user.getRole(), user.getId(), "ASSET_UPDATE",
                "Updated asset: " + asset.getAssetTitle(), ipAddress);

        return mapToAssetResponse(saved, true);
    }

    @Override
    @Transactional
    public void deleteAsset(Long assetId, String userEmail, String ipAddress) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        DigitalAsset asset = digitalAssetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found"));

        if (!asset.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this asset");
        }

        // Delete physical file
        if (asset.getFilePath() != null) {
            try {
                Path path = Paths.get(uploadDir).resolve(asset.getFilePath().replace("/uploads/", ""));
                Files.deleteIfExists(path);
            } catch (IOException ignored) {}
        }

        digitalAssetRepository.delete(asset);

        auditService.log(user.getRole(), user.getId(), "ASSET_DELETE",
                "Deleted asset: " + asset.getAssetTitle(), ipAddress);
    }

    @Override
    public AssetResponse getAssetById(Long assetId, String requestorEmail) {
        User requestor = userRepository.findByEmail(requestorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Requestor not found"));

        DigitalAsset asset = digitalAssetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset not found"));

        if (asset.getUser().getId().equals(requestor.getId())) {
            return mapToAssetResponse(asset, true); // Owner can see decrypted data
        }

        // Check if requestor is the nominee assigned to this asset
        if (asset.getNomineeRelationship() != null && asset.getNomineeRelationship().getNomineeUser().getEmail().equalsIgnoreCase(requestorEmail)) {
            // Check if user status is DECEASED and death verification is APPROVED
            boolean isDeceased = "DECEASED".equalsIgnoreCase(asset.getUser().getStatus());
            boolean isApprovedClaim = successionClaimRepository.findByDeceasedUser_IdAndStatus(asset.getUser().getId(), "APPROVED").isPresent();

            if (isDeceased && isApprovedClaim && "TRANSFER".equalsIgnoreCase(asset.getActionType())) {
                return mapToAssetResponse(asset, true); // Nominee can see decrypted data post-succession
            }
        }

        // Mask credentials otherwise or throw error
        throw new BadRequestException("Access denied. Assets are encrypted and locked.");
    }

    @Override
    public List<AssetResponse> getUserAssets(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return digitalAssetRepository.findByUser_Id(user.getId()).stream()
                .map(asset -> mapToAssetResponse(asset, true)) // Decrypted for owner
                .collect(Collectors.toList());
    }

    @Override
    public List<AssetResponse> getAssignedAssetsForNominee(String nomineeEmail) {
        // Find approved relationships linked to this email
        List<NomineeRelationship> relationships = nomineeRelationshipRepository.findByNomineeUser_EmailAndStatus(nomineeEmail, "APPROVED");
        return relationships.stream()
                .flatMap(rel -> digitalAssetRepository.findByNomineeRelationship_Id(rel.getId()).stream())
                .map(asset -> {
                    // Check if owner is deceased and succession is approved
                    boolean isDeceased = "DECEASED".equalsIgnoreCase(asset.getUser().getStatus());
                    boolean isApprovedClaim = successionClaimRepository.findByDeceasedUser_IdAndStatus(asset.getUser().getId(), "APPROVED").isPresent();

                    if (isDeceased && isApprovedClaim && "TRANSFER".equalsIgnoreCase(asset.getActionType())) {
                        return mapToAssetResponse(asset, true); // Decrypted
                    } else {
                        return mapToAssetResponse(asset, false); // Masked
                    }
                })
                .collect(Collectors.toList());
    }

    private AssetResponse mapToAssetResponse(DigitalAsset asset, boolean decrypt) {
        String data = decrypt
                ? EncryptionUtil.decrypt(asset.getEncryptedSensitiveData())
                : "******** (Locked until death verification approval)";

        return AssetResponse.builder()
                .id(asset.getId())
                .userId(asset.getUser().getId())
                .assetTitle(asset.getAssetTitle())
                .assetCategory(asset.getAssetCategory())
                .description(asset.getDescription())
                .sensitiveData(data)
                .actionType(asset.getActionType())
                .filePath(asset.getFilePath())
                .nomineeId(asset.getNomineeRelationship() != null ? asset.getNomineeRelationship().getId() : null)
                .nomineeName(asset.getNomineeRelationship() != null ? asset.getNomineeRelationship().getNomineeUser().getFullName() : null)
                .createdAt(asset.getCreatedAt())
                .updatedAt(asset.getUpdatedAt())
                .build();
    }
}
