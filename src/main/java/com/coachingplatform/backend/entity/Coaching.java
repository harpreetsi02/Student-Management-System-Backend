package com.coachingplatform.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "coaching")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Coaching {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    private String logoUrl;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;
    private String address;

    @Column(columnDefinition = "TEXT")
    private String aboutUs;

    private String websiteUrl;
    private String plan;

    @Column(nullable = false)
    private boolean isActive = true;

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