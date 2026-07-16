package com.coachingplatform.backend.entity;

import com.coachingplatform.backend.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_user")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppUser {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coaching_id")
    private Coaching coaching;          // SUPER_ADMIN ke liye null rahega

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean isActive = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(unique = true)
    private String enrollmentNumber;

    private String profileImageUrl;
    private java.time.LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private com.coachingplatform.backend.enums.Gender gender;

    private String fatherName;
    private String motherName;
    private String alternatePhone;
    private String city;
    private String state;

    private String subject;   // teacher ki specialization

    @PrePersist
    protected void onCreate() {
        this.id = java.util.UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
    }
}