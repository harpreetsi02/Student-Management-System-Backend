package com.coachingplatform.backend.controller;

import com.coachingplatform.backend.dto.request.*;
import com.coachingplatform.backend.entity.Batch;
import com.coachingplatform.backend.entity.Enrollment;
import com.coachingplatform.backend.repository.BatchRepository;
import com.coachingplatform.backend.repository.CourseRepository;
import com.coachingplatform.backend.repository.EnrollmentRepository;
import com.coachingplatform.backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
@RequiredArgsConstructor
public class TeacherController {

    private final AttendanceService attendanceService;
    private final ResultService     resultService;
    private final BatchRepository batchRepo;
    private final CourseRepository courseRepo;
    private final NoticeService     noticeService;
    private final EnrollmentRepository enrollmentRepository;

    private String getTeacherId(Authentication auth) {
        return (String) auth.getPrincipal();
    }

    private String getCoachingId(Authentication auth) {
        return (String) auth.getDetails();
    }

    // ── Teacher dashboard ──────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(Authentication auth) {
        String teacherId  = getTeacherId(auth);
        String coachingId = getCoachingId(auth);

        List<Batch> batches = batchRepo.findByTeacherId(teacherId);

        List<Map<String, Object>> batchList = batches.stream()
                .map(b -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("batchId",   b.getId());
                    map.put("batchName", b.getName());
                    map.put("course",    b.getCourse().getName());
                    map.put("courseId",  b.getCourse().getId());  // ✅ ye add karo
                    map.put("timing",
                            b.getStartTime() != null
                                    ? b.getStartTime() + " - " + b.getEndTime()
                                    : "N/A");
                    return map;
                })
                .toList();

        List<String> courseNames = batches.stream()
                .map(b -> b.getCourse().getName())
                .distinct()
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("assignedBatches", batchList);
        response.put("assignedCourses", courseNames);
        return ResponseEntity.ok(response);
    }

    // ── Teacher attendance mark kare ───────────────────────
    @PostMapping("/attendance/mark")
    public ResponseEntity<?> markAttendance(
            Authentication auth,
            @RequestBody MarkAttendanceRequest req) {

        String coachingId = getCoachingId(auth);
        String teacherId  = (String) auth.getPrincipal();

        attendanceService.markAttendance(coachingId, teacherId, req);

        return ResponseEntity.ok(
                Map.of("message", "Attendance saved successfully")
        );
    }

    // ── Teacher result upload kare ─────────────────────────
    @PostMapping("/results")
    public ResponseEntity<?> uploadResult(
            Authentication auth,
            @RequestBody AddResultRequest req) {

        String coachingId = getCoachingId(auth);

        // Teacher sirf apne assigned courses ke liye result upload kare
        return ResponseEntity.ok(
                resultService.addResult(coachingId, req)
        );
    }

    // ── Teacher notices dekhe ──────────────────────────────
    @GetMapping("/notices")
    public ResponseEntity<?> getNotices(
            Authentication auth,
            @RequestParam(required = false) String courseId,
            @RequestParam(required = false) String batchId) {
        return ResponseEntity.ok(
                noticeService.getNoticesForStudent(
                        getCoachingId(auth), courseId, batchId));
    }

    // Teacher ke batch ke enrolled students
    @GetMapping("/batches/{batchId}/students")
    @PreAuthorize("hasAnyRole('TEACHER', 'COACHING_ADMIN')")
    public ResponseEntity<?> getBatchStudents(@PathVariable String batchId) {
        List<Enrollment> enrollments = enrollmentRepository.findByBatchId(batchId);

        List<Map<String, Object>> students = enrollments.stream().map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("studentId",        e.getStudent().getId());
            map.put("studentName",      e.getStudent().getName());
            map.put("enrollmentNumber", e.getStudent().getEnrollmentNumber());
            map.put("present",          false);
            return map;
        }).toList();

        return ResponseEntity.ok(students);
    }
}