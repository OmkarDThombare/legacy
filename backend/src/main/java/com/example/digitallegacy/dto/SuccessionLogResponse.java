package com.example.digitallegacy.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuccessionLogResponse {
    private Long id;
    private String deceasedUserEmail;
    private String executedByAdminEmail;
    private LocalDateTime timestamp;
    private String remarks;
}
