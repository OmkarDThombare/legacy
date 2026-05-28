package com.example.digitallegacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actor_role", nullable = false)
    private String actorRole;

    @Column(name = "actor_id")
    private Long actorId; // Nullable if system

    @Column(name = "action_performed", nullable = false)
    private String actionPerformed;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "ip_address")
    private String ipAddress;
}
