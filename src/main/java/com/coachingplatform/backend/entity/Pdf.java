package com.coachingplatform.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pdf")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Pdf {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(name = "coaching_id", nullable = false)
    private String coachingId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String s3Key;       // S3 path — client ko kabhi nahi dena

    private long fileSize;

    @Column(nullable = false)
    private boolean locked = false;

    @Column(nullable = false)
    private int uploadOrder = 0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.id = java.util.UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
    }
}