package com.coachingplatform.backend.dto.response;

import lombok.*;
import java.time.LocalTime;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class BatchResponse {
    private String id;
    private String name;
    private String courseId;
    private String courseName;
    private String teacherId;
    private String teacherName;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean active;
}