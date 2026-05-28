package com.example.digitallegacy.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VoteRequest {

    @NotBlank(message = "Vote value is required")
    private String vote; // APPROVE, REJECT

    private String comments;
}
