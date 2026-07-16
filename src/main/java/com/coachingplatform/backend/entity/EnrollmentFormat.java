package com.coachingplatform.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "enrollment_format")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EnrollmentFormat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String coachingId;

    @Column(nullable = false)
    private String template = "{PREFIX}-{NUMBER}";

    @Column(nullable = false, columnDefinition = "INT DEFAULT 4")
    private int paddingLength = 4;
    private String prefixOverride;
}