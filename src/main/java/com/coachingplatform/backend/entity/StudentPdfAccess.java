package com.coachingplatform.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_pdf_access")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentPdfAccess {

    @Id
    private String id;

    @Column(name = "student_id", nullable = false)
    private String studentId;

    @Column(name = "pdf_id", nullable = false)
    private String pdfId;

    @Column(name = "coaching_id", nullable = false)
    private String coachingId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime grantedAt;

    @PrePersist
    protected void onCreate() {
        this.id        = java.util.UUID.randomUUID().toString();
        this.grantedAt = LocalDateTime.now();
    }
}