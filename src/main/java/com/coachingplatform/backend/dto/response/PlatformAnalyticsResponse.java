package com.coachingplatform.backend.dto.response;

import lombok.*;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class PlatformAnalyticsResponse {
    private long totalCoachings;
    private long activeCoachings;
    private long inactiveCoachings;
    private long totalStudents;
    private long totalTeachers;
    private long totalCourses;
}