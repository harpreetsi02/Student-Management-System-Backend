package com.coachingplatform.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import java.time.LocalDate;
import java.util.List;

@Getter
public class MarkAttendanceRequest {

    @NotNull
    private String batchId;

    @NotNull
    private LocalDate date;

    // Present students ki IDs
    @NotNull
    private List<String> presentStudentIds;
}