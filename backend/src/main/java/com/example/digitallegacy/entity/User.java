package com.example.digitallegacy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "phone_number")
    private String phoneNumber;

    private LocalDate dob;

    private String address;

    @Column(name = "heartbeat_interval")
    private Integer heartbeatInterval; // in days

    @Column(name = "grace_period")
    private Integer gracePeriod; // in days

    @Column(name = "last_heartbeat")
    private LocalDateTime lastHeartbeat;

    @Column(nullable = false)
    private String status; // ACTIVE, GRACE_PERIOD, INACTIVE, DECEASED

    @Column(nullable = false)
    private String role; // ROLE_USER, ROLE_ADMIN, ROLE_NOMINEE

    @OneToMany(mappedBy = "ownerUser", cascade = CascadeType.ALL, orphanRemoval = true)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private java.util.List<NomineeRelationship> nominees;
}
