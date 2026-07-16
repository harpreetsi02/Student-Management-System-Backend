package com.coachingplatform.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class CoachingResponse {
    private String id;
    private String name;
    private String logoUrl;
    private String ownerName;
    private String email;
    private String phone;
    private String address;
    private String plan;
    private boolean isActive;
    private LocalDateTime createdAt;

    // Stats (list mein show karne ke liye)
    private long totalStudents;
    private long totalTeachers;
    private long totalCourses;
}