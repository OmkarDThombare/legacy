package com.example.digitallegacy.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private String email;
    private String fullName;
    private String role;
    private String status;
    private Long id;
}
