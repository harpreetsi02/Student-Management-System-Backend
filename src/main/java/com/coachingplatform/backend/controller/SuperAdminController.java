package com.coachingplatform.backend.controller;

import com.coachingplatform.backend.dto.request.CreateCoachingRequest;
import com.coachingplatform.backend.dto.response.CoachingResponse;
import com.coachingplatform.backend.dto.response.PlatformAnalyticsResponse;
import com.coachingplatform.backend.service.ActivityLogService;
import com.coachingplatform.backend.service.CoachingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/super-admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")   // Poora controller sirf SUPER_ADMIN ke liye
@RequiredArgsConstructor
public class SuperAdminController {

    private final CoachingService coachingService;
    private final ActivityLogService activityLogService;

    // Coaching create
    @PostMapping("/coachings")
    public ResponseEntity<CoachingResponse> createCoaching(
            @Valid @RequestBody CreateCoachingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(coachingService.createCoaching(request));
    }

    // Sab coachings list
    @GetMapping("/coachings")
    public ResponseEntity<List<CoachingResponse>> getAllCoachings() {
        return ResponseEntity.ok(coachingService.getAllCoachings());
    }

    // Ek coaching detail
    @GetMapping("/coachings/{id}")
    public ResponseEntity<CoachingResponse> getCoaching(@PathVariable String id) {
        return ResponseEntity.ok(coachingService.getCoachingById(id));
    }

    // Activate
    @PatchMapping("/coachings/{id}/activate")
    public ResponseEntity<?> activate(@PathVariable String id) {
        coachingService.updateStatus(id, true);
        return ResponseEntity.ok(Map.of("message", "Coaching activated"));
    }

    // Deactivate
    @PatchMapping("/coachings/{id}/deactivate")
    public ResponseEntity<?> deactivate(@PathVariable String id) {
        coachingService.updateStatus(id, false);
        return ResponseEntity.ok(Map.of("message", "Coaching deactivated"));
    }

    // Platform analytics
    @GetMapping("/analytics")
    public ResponseEntity<PlatformAnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(coachingService.getAnalytics());
    }

    // Activity logs
    @GetMapping("/activity-logs")
    public ResponseEntity<?> getLogs() {
        return ResponseEntity.ok(activityLogService.getAllLogs());
    }

    @GetMapping("/coachings/{id}/activity-logs")
    public ResponseEntity<?> getCoachingLogs(@PathVariable String id) {
        return ResponseEntity.ok(activityLogService.getCoachingLogs(id));
    }
}