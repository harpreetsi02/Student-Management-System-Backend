package com.coachingplatform.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import java.time.LocalTime;

@Getter
public class CreateBatchRequest {

    @NotBlank(message = "Batch name required")
    private String name;

    @NotBlank(message = "Course ID required")
    private String courseId;

    private String teacherId;
    private LocalTime startTime;
    private LocalTime endTime;
}