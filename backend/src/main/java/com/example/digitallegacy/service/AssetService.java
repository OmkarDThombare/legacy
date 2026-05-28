package com.example.digitallegacy.service;

import com.example.digitallegacy.dto.AssetRequest;
import com.example.digitallegacy.dto.AssetResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface AssetService {
    AssetResponse createAsset(String userEmail, AssetRequest request, MultipartFile assetFile, String ipAddress);
    AssetResponse updateAsset(Long assetId, String userEmail, AssetRequest request, MultipartFile assetFile, String ipAddress);
    void deleteAsset(Long assetId, String userEmail, String ipAddress);
    AssetResponse getAssetById(Long assetId, String requestorEmail);
    List<AssetResponse> getUserAssets(String userEmail);
    List<AssetResponse> getAssignedAssetsForNominee(String nomineeEmail);
}
