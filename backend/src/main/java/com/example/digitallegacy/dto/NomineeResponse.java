package com.example.digitallegacy.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NomineeResponse {
    private Long id;
    private Long userId;
    private String userEmail;
    private String nomineeName;
    private String email;
    private String phone;
    private String relationshipType;
    private String nomineeStatus;
}
