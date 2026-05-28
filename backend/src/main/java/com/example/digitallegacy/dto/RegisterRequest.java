package com.example.digitallegacy.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String phoneNumber;
    
    private LocalDate dob;

    private String address;

    private Integer heartbeatInterval; // in days

    private Integer gracePeriod; // in days

    @NotBlank(message = "Role is required")
    private String role; // ROLE_USER, ROLE_ADMIN, ROLE_NOMINEE
}
