package com.coachingplatform.backend.entity;

import com.coachingplatform.backend.enums.CourseStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "course")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Course {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coaching_id", nullable = false)
    private Coaching coaching;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String thumbnailUrl;
    private String category;
    private String duration;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalFees = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal registrationFees = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal monthlyFees = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;

    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxStudents;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseStatus status = CourseStatus.ACTIVE;

    private boolean certificateAvailable = false;
    private String courseLanguage = "Hindi";

    @Column(columnDefinition = "TEXT")
    private String prerequisites;

    private String shortCode;   // enrollment number mein {COURSE} token ke liye

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.id = java.util.UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}