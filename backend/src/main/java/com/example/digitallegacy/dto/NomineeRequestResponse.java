package com.example.digitallegacy.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NomineeRequestResponse {
    private Long id;
    private Long userId;
    private String userFullName;
    private String userEmail;
    private String nomineeName;
    private String email;
    private String phone;
    private String relationshipType;
    private String nocFilePath;
    private String status;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
