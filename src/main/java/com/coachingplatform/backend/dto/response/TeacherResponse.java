package com.coachingplatform.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class TeacherResponse {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String subject;
    private String city;
    private String state;
    private boolean active;
    private LocalDateTime createdAt;

    // Teacher ke assigned courses aur batches
    private List<String> assignedCourses;
    private List<String> assignedBatches;
}