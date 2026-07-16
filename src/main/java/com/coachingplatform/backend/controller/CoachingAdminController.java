package com.coachingplatform.backend.controller;

import com.coachingplatform.backend.dto.request.*;
import com.coachingplatform.backend.dto.response.*;
import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.*;
import com.coachingplatform.backend.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coaching-admin")
@PreAuthorize("hasRole('COACHING_ADMIN')")
@RequiredArgsConstructor
public class CoachingAdminController {

    private final CoachingService coachingService;
    private final StudentService  studentService;
    private final CourseService courseService;
    private final TeacherService teacherService;

    private final AttendanceService attendanceService;
    private final FeesService       feesService;
    private final ResultService     resultService;
    private final NoticeService     noticeService;

    private final EnrollmentRepository enrollmentRepo;
    private final EnrollmentFormatRepository enrollmentFormatRepository;
    private final CourseRepository courseRepo;
    private final BatchRepository batchRepo;
    private final AppUserRepository userRepo;

    private final FeesPaymentRepository feesPaymentRepository;
    private final StudentPdfAccessRepository studentPdfAccessRepository;
    private final PdfService pdfService;

    // ── Helper — token se coachingId nikalo ───────────────
    private String getCoachingId(Authentication auth) {
        return (String) auth.getDetails();  // JwtAuthFilter mein set kiya tha
    }

    // ── Profile update ─────────────────────────────────────
    @PutMapping("/profile")
    public ResponseEntity<CoachingResponse> updateProfile(
            Authentication auth,
            @Valid @RequestBody UpdateCoachingProfileRequest req) {
        String coachingId = getCoachingId(auth);
        return ResponseEntity.ok(coachingService.updateProfile(coachingId, req));
    }

    // ── Profile dekho ──────────────────────────────────────
    @GetMapping("/profile")
    public ResponseEntity<CoachingResponse> getProfile(Authentication auth) {
        return ResponseEntity.ok(
                coachingService.getCoachingById(getCoachingId(auth)));
    }

    // ── Student create ─────────────────────────────────────
    @PostMapping("/students")
    public ResponseEntity<StudentResponse> createStudent(
            Authentication auth,
            @Valid @RequestBody CreateStudentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.createStudent(getCoachingId(auth), req));
    }

    // ── Students list (optional search) ───────────────────
    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<List<StudentResponse>> getStudents(
            Authentication auth,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(
                studentService.getStudents(getCoachingId(auth), search));
    }

    // ── Student by ID ──────────────────────────────────────
    @GetMapping("/students/{id}")
    public ResponseEntity<StudentResponse> getStudent(
            Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(
                studentService.getStudentById(getCoachingId(auth), id));
    }

    // ── Student delete ─────────────────────────────────────
    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(
            Authentication auth, @PathVariable String id) {
        studentService.deleteStudent(getCoachingId(auth), id);
        return ResponseEntity.ok(Map.of("message", "Student deleted"));
    }

    // ── Student activate/deactivate ────────────────────────
    @PatchMapping("/students/{id}/activate")
    public ResponseEntity<?> activateStudent(
            Authentication auth, @PathVariable String id) {
        studentService.toggleStatus(getCoachingId(auth), id, true);
        return ResponseEntity.ok(Map.of("message", "Student activated"));
    }

    @PatchMapping("/students/{id}/deactivate")
    public ResponseEntity<?> deactivateStudent(
            Authentication auth, @PathVariable String id) {
        studentService.toggleStatus(getCoachingId(auth), id, false);
        return ResponseEntity.ok(Map.of("message", "Student deactivated"));
    }

// ═══════════════════════════════════════════
//  COURSE APIs
// ═══════════════════════════════════════════

    @PostMapping("/courses")
    public ResponseEntity<CourseResponse> createCourse(
            Authentication auth,
            @Valid @RequestBody CreateCourseRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createCourse(getCoachingId(auth), req));
    }

    @GetMapping("/courses")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<List<CourseResponse>> getCourses(
            Authentication auth,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(
                courseService.getCourses(getCoachingId(auth), search));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<CourseResponse> getCourse(
            Authentication auth,
            @PathVariable String courseId) {
        return ResponseEntity.ok(
                courseService.getCourseById(getCoachingId(auth), courseId));
    }

    @DeleteMapping("/courses/{courseId}")
    public ResponseEntity<?> deleteCourse(
            Authentication auth,
            @PathVariable String courseId) {
        courseService.deleteCourse(getCoachingId(auth), courseId);
        return ResponseEntity.ok(Map.of("message", "Course deleted"));
    }

// ═══════════════════════════════════════════
//  BATCH APIs
// ═══════════════════════════════════════════

    @PostMapping("/batches")
    public ResponseEntity<BatchResponse> createBatch(
            Authentication auth,
            @Valid @RequestBody CreateBatchRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createBatch(getCoachingId(auth), req));
    }

    @GetMapping("/courses/{courseId}/batches")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<List<BatchResponse>> getBatches(
            @PathVariable String courseId) {
        return ResponseEntity.ok(courseService.getBatchesByCourse(courseId));
    }

    @DeleteMapping("/batches/{batchId}")
    @PreAuthorize("hasRole('COACHING_ADMIN')")
    public ResponseEntity<?> deleteBatch(
            Authentication auth,
            @PathVariable String batchId) {

        Batch batch = batchRepo.findByIdAndCoachingId(
                        batchId, getCoachingId(auth))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Batch not found"));

        batchRepo.delete(batch);
        return ResponseEntity.ok(Map.of("message", "Batch deleted"));
    }

// ═══════════════════════════════════════════
//  MODULE APIs
// ═══════════════════════════════════════════

    @PostMapping("/courses/{courseId}/modules")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<ModuleResponse> createModule(
            Authentication auth,
            @PathVariable String courseId,
            @Valid @RequestBody CreateModuleRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createModule(getCoachingId(auth), courseId, req));
    }

    @GetMapping("/courses/{courseId}/modules")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<List<ModuleResponse>> getModules(
            Authentication auth,
            @PathVariable String courseId) {
        return ResponseEntity.ok(
                courseService.getModules(getCoachingId(auth), courseId));
    }

    @PutMapping("/courses/{courseId}/modules/reorder")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> reorderModules(
            Authentication auth,
            @PathVariable String courseId,
            @RequestBody ReorderModulesRequest req) {
        courseService.reorderModules(getCoachingId(auth), courseId, req);
        return ResponseEntity.ok(Map.of("message", "Modules reordered"));
    }

    @DeleteMapping("/courses/{courseId}/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> deleteModule(
            Authentication auth,
            @PathVariable String courseId,
            @PathVariable String moduleId) {
        courseService.deleteModule(getCoachingId(auth), courseId, moduleId);
        return ResponseEntity.ok(Map.of("message", "Module deleted"));
    }

    // ═══════════════════════════════════════════
    //  TEACHER APIs
    // ═══════════════════════════════════════════

    @PostMapping("/teachers")
    public ResponseEntity<TeacherResponse> createTeacher(
            Authentication auth,
            @Valid @RequestBody CreateTeacherRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(teacherService.createTeacher(getCoachingId(auth), req));
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<TeacherResponse>> getTeachers(
            Authentication auth,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(
                teacherService.getTeachers(getCoachingId(auth), search));
    }

    @GetMapping("/teachers/{id}")
    public ResponseEntity<TeacherResponse> getTeacher(
            Authentication auth,
            @PathVariable String id) {
        return ResponseEntity.ok(
                teacherService.getTeacherById(getCoachingId(auth), id));
    }

    @DeleteMapping("/teachers/{id}")
    public ResponseEntity<?> deleteTeacher(
            Authentication auth,
            @PathVariable String id) {
        teacherService.deleteTeacher(getCoachingId(auth), id);
        return ResponseEntity.ok(Map.of("message", "Teacher deleted"));
    }

    @PatchMapping("/teachers/{id}/activate")
    public ResponseEntity<?> activateTeacher(
            Authentication auth,
            @PathVariable String id) {
        teacherService.toggleStatus(getCoachingId(auth), id, true);
        return ResponseEntity.ok(Map.of("message", "Teacher activated"));
    }

    @PatchMapping("/teachers/{id}/deactivate")
    public ResponseEntity<?> deactivateTeacher(
            Authentication auth,
            @PathVariable String id) {
        teacherService.toggleStatus(getCoachingId(auth), id, false);
        return ResponseEntity.ok(Map.of("message", "Teacher deactivated"));
    }

    // ═══════════════════════════════════════════
    //  ATTENDANCE APIs
    // ═══════════════════════════════════════════

    @PostMapping("/attendance/mark")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> markAttendance(
            Authentication auth,
            @Valid @RequestBody MarkAttendanceRequest req) {
        String userId = (String) auth.getPrincipal();
        attendanceService.markAttendance(getCoachingId(auth), userId, req);
        return ResponseEntity.ok(Map.of("message", "Attendance marked"));
    }

    @GetMapping("/attendance/batch/{batchId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> getBatchAttendance(
            Authentication auth,
            @PathVariable String batchId,
            @RequestParam String date) {
        return ResponseEntity.ok(
                attendanceService.getBatchAttendance(
                        getCoachingId(auth), batchId,
                        java.time.LocalDate.parse(date)));
    }

    @GetMapping("/attendance/student/{studentId}/batch/{batchId}")
    public ResponseEntity<?> getStudentAttendance(
            @PathVariable String studentId,
            @PathVariable String batchId) {
        return ResponseEntity.ok(
                attendanceService.getStudentAttendanceSummary(studentId, batchId));
    }

// ═══════════════════════════════════════════
//  FEES APIs
// ═══════════════════════════════════════════

    @PostMapping("/fees/payment")
    public ResponseEntity<?> addPayment(
            Authentication auth,
            @Valid @RequestBody AddFeesRequest req) {
        return ResponseEntity.ok(
                feesService.addPayment(getCoachingId(auth), req));
    }

    @GetMapping("/fees/student/{studentId}/course/{courseId}")
    public ResponseEntity<?> getFeesSummary(
            Authentication auth,
            @PathVariable String studentId,
            @PathVariable String courseId) {
        return ResponseEntity.ok(
                feesService.getFeesSummary(getCoachingId(auth), studentId, courseId));
    }

    @GetMapping("/fees/recent")
    public ResponseEntity<?> getRecentPayments(Authentication auth) {
        String coachingId = getCoachingId(auth);

        List<Map<String, Object>> payments = feesPaymentRepository
                .findTop5ByCoachingIdOrderByCreatedAtDesc(coachingId)
                .stream()
                .map(p -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("studentName",  p.getStudent().getName());
                    map.put("courseName",   p.getCourse().getName());
                    map.put("amount",       p.getAmount());
                    map.put("paymentType",  p.getPaymentType());
                    map.put("paymentDate",  p.getPaymentDate());
                    return map;
                })
                .toList();

        return ResponseEntity.ok(payments);
    }

// ═══════════════════════════════════════════
//  RESULTS APIs
// ═══════════════════════════════════════════

    @PostMapping("/results")
    public ResponseEntity<?> addResult(
            Authentication auth,
            @Valid @RequestBody AddResultRequest req) {
        return ResponseEntity.ok(
                resultService.addResult(getCoachingId(auth), req));
    }

    @GetMapping("/results/student/{studentId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> getStudentResults(
            Authentication auth,
            @PathVariable String studentId) {
        return ResponseEntity.ok(
                resultService.getStudentResults(getCoachingId(auth), studentId));
    }

// ═══════════════════════════════════════════
//  NOTICE APIs
// ═══════════════════════════════════════════

    @PostMapping("/notices")
    public ResponseEntity<?> createNotice(
            Authentication auth,
            @Valid @RequestBody CreateNoticeRequest req) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(
                noticeService.createNotice(getCoachingId(auth), userId, req));
    }

    @GetMapping("/notices")
    public ResponseEntity<?> getNotices(Authentication auth) {
        return ResponseEntity.ok(
                noticeService.getGeneralNotices(getCoachingId(auth)));
    }

    @DeleteMapping("/notices/{noticeId}")
    public ResponseEntity<?> deleteNotice(
            Authentication auth,
            @PathVariable String noticeId) {
        noticeService.deleteNotice(getCoachingId(auth), noticeId);
        return ResponseEntity.ok(Map.of("message", "Notice deleted"));
    }

    // ═══════════════════════════════════════════
    //  Enroll student APIs
    // ═══════════════════════════════════════════
    @PostMapping("/students/{studentId}/enroll")
    public ResponseEntity<?> enrollStudent(
            Authentication auth,
            @PathVariable String studentId,
            @RequestParam String courseId,
            @RequestParam String batchId) {
        studentService.enrollStudent(
                getCoachingId(auth), studentId, courseId, batchId);
        return ResponseEntity.ok(Map.of("message", "Student enrolled successfully"));
    }

    // ═══════════════════════════════════════════
    //  PDF access management
    // ═══════════════════════════════════════════

    @PostMapping("/pdfs/{pdfId}/grant/{studentId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> grantPdfAccess(
            Authentication auth,
            @PathVariable String pdfId,
            @PathVariable String studentId) {
        pdfService.grantAccess(getCoachingId(auth), pdfId, studentId);
        return ResponseEntity.ok(Map.of("message", "Access granted"));
    }

    @DeleteMapping("/pdfs/{pdfId}/revoke/{studentId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> revokePdfAccess(
            Authentication auth,
            @PathVariable String pdfId,
            @PathVariable String studentId) {
        pdfService.revokeAccess(pdfId, studentId);
        return ResponseEntity.ok(Map.of("message", "Access revoked"));
    }

    @PostMapping("/pdfs/{pdfId}/grant-batch/{batchId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> grantPdfToBatch(
            Authentication auth,
            @PathVariable String pdfId,
            @PathVariable String batchId) {

        List<String> studentIds = enrollmentRepo
                .findByBatchId(batchId)
                .stream()
                .map(e -> e.getStudent().getId())
                .toList();

        pdfService.grantAccessToBatch(
                getCoachingId(auth), pdfId, studentIds);

        return ResponseEntity.ok(Map.of(
                "message", studentIds.size() + " students granted access"));
    }

    // PDF ki access list — kaun kaun dekh sakta hai
    @GetMapping("/pdfs/{pdfId}/access")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN', 'TEACHER')")
    public ResponseEntity<?> getPdfAccessList(
            Authentication auth,
            @PathVariable String pdfId) {

        List<StudentPdfAccess> accessList =
                studentPdfAccessRepository.findByPdfId(pdfId);

        List<Map<String, Object>> result = accessList.stream().map(a -> {
            AppUser student = userRepo.findById(a.getStudentId())
                    .orElse(null);
            Map<String, Object> map = new HashMap<>();
            map.put("studentId",        a.getStudentId());
            map.put("studentName",      student != null ? student.getName() : "Unknown");
            map.put("enrollmentNumber", student != null ? student.getEnrollmentNumber() : "");
            map.put("grantedAt",        a.getGrantedAt());
            return map;
        }).toList();

        return ResponseEntity.ok(result);
    }

    @PostMapping("/enrollment-format")
    public ResponseEntity<?> saveEnrollmentFormat(
            Authentication auth,
            @RequestBody Map<String, Object> req) {

        String coachingId = getCoachingId(auth);
        String template   = (String) req.get("template");
        int padding       = Integer.parseInt(
                req.get("paddingLength").toString());

        EnrollmentFormat fmt = enrollmentFormatRepository
                .findByCoachingId(coachingId)
                .orElse(EnrollmentFormat.builder()
                        .coachingId(coachingId)
                        .build());

        fmt.setTemplate(template);
        fmt.setPaddingLength(padding);
        enrollmentFormatRepository.save(fmt);

        return ResponseEntity.ok(Map.of("message", "Format saved!"));
    }

    @GetMapping("/enrollment-format")
    public ResponseEntity<?> getEnrollmentFormat(Authentication auth) {
        String coachingId = getCoachingId(auth);
        return ResponseEntity.ok(
                enrollmentFormatRepository
                        .findByCoachingId(coachingId)
                        .orElse(EnrollmentFormat.builder()
                                .template("{PREFIX}-{NUMBER}")
                                .paddingLength(4)
                                .build())
        );
    }
}