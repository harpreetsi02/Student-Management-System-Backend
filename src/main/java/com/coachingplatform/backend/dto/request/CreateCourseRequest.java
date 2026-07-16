package com.coachingplatform.backend.dto.request;

import com.coachingplatform.backend.enums.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class CreateCourseRequest {

    @NotBlank(message = "Course name required")
    private String name;

    private String description;
    private String category;
    private String duration;
    private BigDecimal totalFees;
    private BigDecimal registrationFees;
    private BigDecimal monthlyFees;
    private BigDecimal discount;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer maxStudents;
    private CourseStatus status = CourseStatus.ACTIVE;
    private boolean certificateAvailable;
    private String courseLanguage;
    private String prerequisites;
    private String shortCode;   // e.g. "PY", "WD", "SSC"
}