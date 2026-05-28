package com.example.digitallegacy.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phoneNumber;
    private LocalDate dob;
    private String address;
    private Integer heartbeatInterval;
    private Integer gracePeriod;
    private LocalDateTime lastHeartbeat;
    private String status;
    private String role;
}
