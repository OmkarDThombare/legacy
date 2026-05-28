package com.example.digitallegacy.controller;

import com.example.digitallegacy.dto.AssetRequest;
import com.example.digitallegacy.dto.AssetResponse;
import com.example.digitallegacy.dto.MessageResponse;
import com.example.digitallegacy.service.AssetService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssetResponse> createAsset(
            @RequestParam("assetTitle") String assetTitle,
            @RequestParam("assetCategory") String assetCategory,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("sensitiveData") String sensitiveData,
            @RequestParam("actionType") String actionType,
            @RequestParam(value = "nomineeId", required = false) Long nomineeId,
            @RequestPart(value = "assetFile", required = false) MultipartFile assetFile,
            Principal principal,
            HttpServletRequest servletRequest) {

        AssetRequest request = AssetRequest.builder()
                .assetTitle(assetTitle)
                .assetCategory(assetCategory)
                .description(description)
                .sensitiveData(sensitiveData)
                .actionType(actionType)
                .nomineeId(nomineeId)
                .build();

        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(assetService.createAsset(principal.getName(), request, assetFile, ip));
    }

    @PutMapping(value = "/{assetId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AssetResponse> updateAsset(
            @PathVariable Long assetId,
            @RequestParam("assetTitle") String assetTitle,
            @RequestParam("assetCategory") String assetCategory,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("sensitiveData") String sensitiveData,
            @RequestParam("actionType") String actionType,
            @RequestParam(value = "nomineeId", required = false) Long nomineeId,
            @RequestPart(value = "assetFile", required = false) MultipartFile assetFile,
            Principal principal,
            HttpServletRequest servletRequest) {

        AssetRequest request = AssetRequest.builder()
                .assetTitle(assetTitle)
                .assetCategory(assetCategory)
                .description(description)
                .sensitiveData(sensitiveData)
                .actionType(actionType)
                .nomineeId(nomineeId)
                .build();

        String ip = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(assetService.updateAsset(assetId, principal.getName(), request, assetFile, ip));
    }

    @DeleteMapping("/{assetId}")
    public ResponseEntity<MessageResponse> deleteAsset(@PathVariable Long assetId, Principal principal, HttpServletRequest servletRequest) {
        String ip = servletRequest.getRemoteAddr();
        assetService.deleteAsset(assetId, principal.getName(), ip);
        return ResponseEntity.ok(new MessageResponse("Asset deleted successfully"));
    }

    @GetMapping("/{assetId}")
    public ResponseEntity<AssetResponse> getAsset(@PathVariable Long assetId, Principal principal) {
        return ResponseEntity.ok(assetService.getAssetById(assetId, principal.getName()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<AssetResponse>> getMyAssets(Principal principal) {
        return ResponseEntity.ok(assetService.getUserAssets(principal.getName()));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasAnyRole('ROLE_NOMINEE', 'ROLE_USER')")
    public ResponseEntity<List<AssetResponse>> getAssignedAssets(Principal principal) {
        return ResponseEntity.ok(assetService.getAssignedAssetsForNominee(principal.getName()));
    }
}
