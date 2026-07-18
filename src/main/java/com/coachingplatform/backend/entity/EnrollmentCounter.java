package com.coachingplatform.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "enrollment_counter")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EnrollmentCounter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String coachingId;

    @Column(nullable = false, unique = true)
    private String counterKey;

    @Column(nullable = false, name = "sequence_value")
    private long lastValue = 0;
}