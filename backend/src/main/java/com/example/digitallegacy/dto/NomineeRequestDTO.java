package com.example.digitallegacy.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NomineeRequestDTO {

    @NotBlank(message = "Nominee name is required")
    private String nomineeName;

    @NotBlank(message = "Nominee email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Nominee phone number is required")
    private String phone;

    @NotBlank(message = "Relationship type is required")
    private String relationshipType;
}
