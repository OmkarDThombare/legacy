package com.example.digitallegacy.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetResponse {
    private Long id;
    private Long userId;
    private String assetTitle;
    private String assetCategory;
    private String description;
    private String sensitiveData; // Decrypted or masked
    private String actionType;
    private String filePath;
    private Long nomineeId;
    private String nomineeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
