package com.coachingplatform.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class AddResultRequest {

    @NotNull  private String studentId;
    @NotNull  private String courseId;
    @NotBlank private String testName;
    @NotNull  private BigDecimal totalMarks;
    @NotNull  private BigDecimal obtainedMarks;
    @NotNull  private LocalDate testDate;
    private String remarks;
}