package com.coachingplatform.backend.controller;

import com.coachingplatform.backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentController {

    private final StudentDashboardService dashboardService;

    private String getStudentId(Authentication auth) {
        return (String) auth.getPrincipal();
    }

    private String getCoachingId(Authentication auth) {
        return (String) auth.getDetails();
    }

    // ── Complete dashboard ─────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(Authentication auth) {
        return ResponseEntity.ok(
                dashboardService.getDashboard(
                        getStudentId(auth), getCoachingId(auth)));
    }

    // ── Roadmap ────────────────────────────────────────────
    @GetMapping("/roadmap/{courseId}")
    public ResponseEntity<?> getRoadmap(
            Authentication auth,
            @PathVariable String courseId) {
        return ResponseEntity.ok(
                dashboardService.getRoadmap(getStudentId(auth), courseId));
    }

    // ── Attendance ─────────────────────────────────────────
    @GetMapping("/attendance/{batchId}")
    public ResponseEntity<?> getAttendance(
            Authentication auth,
            @PathVariable String batchId) {
        return ResponseEntity.ok(
                dashboardService.getAttendanceSummary(
                        getStudentId(auth), batchId));
    }

    // ── Fees ───────────────────────────────────────────────
    @GetMapping("/fees/{courseId}")
    public ResponseEntity<?> getFees(
            Authentication auth,
            @PathVariable String courseId) {
        return ResponseEntity.ok(
                dashboardService.getFeesSummary(
                        getStudentId(auth), courseId));
    }

    // ── Results ────────────────────────────────────────────
    @GetMapping("/results")
    public ResponseEntity<?> getResults(Authentication auth) {
        return ResponseEntity.ok(
                dashboardService.getResults(
                        getStudentId(auth), getCoachingId(auth)));
    }

    // ── Notices ────────────────────────────────────────────
    @GetMapping("/notices")
    public ResponseEntity<?> getNotices(
            Authentication auth,
            @RequestParam(required = false) String courseId,
            @RequestParam(required = false) String batchId) {
        return ResponseEntity.ok(
                dashboardService.getNotices(
                        getCoachingId(auth),
                        courseId, batchId));
    }

    // ── PDF view (pre-signed URL) ──────────────────────────
    @GetMapping("/pdf/{pdfId}/view")
    public ResponseEntity<?> viewPdf(
            Authentication auth,
            @PathVariable String pdfId) {
        return ResponseEntity.ok(
                dashboardService.getPdfViewUrl(
                        getCoachingId(auth),
                        pdfId,
                        getStudentId(auth)));
    }
}