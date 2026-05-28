package com.example.digitallegacy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetRequest {

    @NotBlank(message = "Asset title is required")
    private String assetTitle;

    @NotBlank(message = "Asset category is required")
    private String assetCategory;

    private String description;

    @NotBlank(message = "Sensitive data is required")
    private String sensitiveData; // This will be encrypted by the backend

    @NotBlank(message = "Action type is required")
    private String actionType; // TRANSFER, DELETE

    private Long nomineeId; // Map to nominees list
}
