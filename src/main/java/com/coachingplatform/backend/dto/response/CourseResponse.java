package com.coachingplatform.backend.dto.response;

import com.coachingplatform.backend.enums.CourseStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class CourseResponse {
    private String id;
    private String name;
    private String description;
    private String thumbnailUrl;
    private String category;
    private String duration;
    private BigDecimal totalFees;
    private BigDecimal registrationFees;
    private BigDecimal monthlyFees;
    private BigDecimal discount;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxStudents;
    private CourseStatus status;
    private boolean certificateAvailable;
    private String courseLanguage;
    private String prerequisites;
    private String shortCode;
    private long totalStudents;
    private long totalBatches;
    private LocalDateTime createdAt;
}