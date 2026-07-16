package com.coachingplatform.backend.service;

import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.entity.Module;
import com.coachingplatform.backend.enums.UnlockType;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

import  java.util.ArrayList;
import  java.util.HashMap;
import  java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentDashboardService {

    private final AppUserRepository    userRepo;
    private final CourseRepository     courseRepo;
    private final BatchRepository      batchRepo;
    private final ModuleRepository     moduleRepo;
    private final PdfRepository        pdfRepo;
    private final AttendanceRepository attendanceRepo;
    private final FeesPaymentRepository feesRepo;
    private final ResultRepository     resultRepo;
    private final NoticeRepository     noticeRepo;
    private final PdfService           pdfService;

    // ── Complete Dashboard ─────────────────────────────────
    public Map<String, Object> getDashboard(String studentId, String coachingId) {

        AppUser student = userRepo.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        // Student ke batches nikalo
        List<Batch> batches = batchRepo.findByStudentId(studentId);

        List<Map<String, Object>> courseInfo = new ArrayList<>();

        for (Batch b : batches) {
            Course c = b.getCourse();
            long present  = attendanceRepo.countPresentDays(studentId, b.getId());
            long total    = attendanceRepo.countTotalDays(studentId, b.getId());
            double attPct = total > 0 ? (present * 100.0 / total) : 0;

            Map<String, Object> info = new HashMap<>();
            info.put("courseId",      c.getId());
            info.put("courseName",    c.getName());
            info.put("batchId",       b.getId());
            info.put("batchName",     b.getName());
            info.put("batchTiming",   b.getStartTime() != null
                    ? b.getStartTime() + " - " + b.getEndTime()
                    : "N/A");
            info.put("teacherName",   b.getTeacher() != null
                    ? b.getTeacher().getName() : "N/A");
            info.put("attendancePct", Math.round(attPct));
            courseInfo.add(info);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("studentId",        student.getId());
        result.put("name",             student.getName());
        result.put("email",            student.getEmail());
        result.put("phone",            student.getPhone());
        result.put("enrollmentNumber", student.getEnrollmentNumber() != null
                ? student.getEnrollmentNumber() : "");
        result.put("profileImageUrl",  student.getProfileImageUrl() != null
                ? student.getProfileImageUrl() : "");
        result.put("courses",          courseInfo);
        return result;
    }

    // ── Roadmap with unlock status ─────────────────────────
    public List<Map<String, Object>> getRoadmap(String studentId, String courseId) {

        List<Module> modules = moduleRepo
                .findByCourseIdOrderByOrderIndexAsc(courseId);

        // Student ki attendance nikalo — fees-based unlock ke liye
        // (simplified: agar module unlocked hai toh accessible)

        boolean foundCurrent = false;
        List<Map<String, Object>> result = new ArrayList<>();

        for (Module m : modules) {
            String status = resolveModuleStatus(m, studentId, foundCurrent);
            if (status.equals("current")) foundCurrent = true;

            // PDFs list (locked nahi hain wo)
            List<Map<String, Object>> pdfs = pdfRepo
                    .findByModuleIdOrderByUploadOrderAsc(m.getId())
                    .stream()
                    .filter(p -> !p.isLocked())
                    .map(p -> Map.of(
                            "id",    (Object) p.getId(),
                            "title", p.getTitle()
                    ))
                    .toList();

            result.add(Map.of(
                    "moduleId",    m.getId(),
                    "moduleName",  m.getName(),
                    "description", m.getDescription() != null ? m.getDescription() : "",
                    "orderIndex",  m.getOrderIndex(),
                    "status",      status,   // completed / current / locked / upcoming
                    "unlockType",  m.getUnlockType(),
                    "pdfs",        status.equals("locked") ? List.of() : pdfs
            ));
        }

        return result;
    }

    // ── Attendance Summary ─────────────────────────────────
    public Map<String, Object> getAttendanceSummary(String studentId,
                                                    String batchId) {
        long present = attendanceRepo.countPresentDays(studentId, batchId);
        long total   = attendanceRepo.countTotalDays(studentId, batchId);
        long absent  = total - present;
        double pct   = total > 0 ? (present * 100.0 / total) : 0;

        // Detail records
        List<Map<String, Object>> records =
                attendanceRepo.findByStudentIdAndBatchId(studentId, batchId)
                        .stream()
                        .map(a -> Map.of(
                                "date",    (Object) a.getDate(),
                                "present", a.isPresent()
                        ))
                        .toList();

        return Map.of(
                "presentDays", present,
                "absentDays",  absent,
                "totalDays",   total,
                "percentage",  Math.round(pct),
                "records",     records
        );
    }

    // ── Fees Summary ───────────────────────────────────────
    public Map<String, Object> getFeesSummary(String studentId, String courseId) {

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        var paid = feesRepo.totalPaidByStudentAndCourse(studentId, courseId);
        var due  = course.getTotalFees().subtract(paid);

        List<Map<String, Object>> history =
                feesRepo.findByStudentIdAndCourseId(studentId, courseId)
                        .stream()
                        .map(p -> Map.of(
                                "amount",  (Object) p.getAmount(),
                                "type",    p.getPaymentType(),
                                "date",    p.getPaymentDate(),
                                "remarks", p.getRemarks() != null ? p.getRemarks() : ""
                        ))
                        .toList();

        return Map.of(
                "totalFees",      course.getTotalFees(),
                "paidAmount",     paid,
                "dueAmount",      due.signum() < 0
                        ? java.math.BigDecimal.ZERO : due,
                "paymentHistory", history
        );
    }

    // ── Results ────────────────────────────────────────────
    public List<Map<String, Object>> getResults(String studentId,
                                                String coachingId) {
//        return resultRepo.findByCoachingIdAndStudentId(coachingId, studentId)
//                .stream()
//                .map(r -> {
//                    double pct = r.getTotalMarks().doubleValue() > 0
//                            ? r.getObtainedMarks().doubleValue()
//                            / r.getTotalMarks().doubleValue() * 100
//                            : 0;
//                    return (Map<String, Object>) Map.of(
//                            "testName",      r.getTestName(),
//                            "totalMarks",    r.getTotalMarks(),
//                            "obtainedMarks", r.getObtainedMarks(),
//                            "percentage",    Math.round(pct),
//                            "testDate",      r.getTestDate(),
//                            "courseName",    r.getCourse().getName()
//                    );
//                })
//                .toList();
        List<Map<String, Object>> results = new ArrayList<>();

        for (Result r : resultRepo.findByCoachingIdAndStudentId(coachingId, studentId)) {
            double pct = r.getTotalMarks().doubleValue() > 0
                    ? r.getObtainedMarks().doubleValue()
                    / r.getTotalMarks().doubleValue() * 100
                    : 0;

            Map<String, Object> map = new HashMap<>();
            map.put("testName",      r.getTestName());
            map.put("totalMarks",    r.getTotalMarks());
            map.put("obtainedMarks", r.getObtainedMarks());
            map.put("percentage",    Math.round(pct));
            map.put("testDate",      r.getTestDate());
            map.put("courseName",    r.getCourse().getName());
            results.add(map);
        }

        return results;
    }

    // ── Notices ────────────────────────────────────────────
    public List<Notice> getNotices(String coachingId,
                                   String courseId,
                                   String batchId) {
        if (courseId != null && batchId != null)
            return noticeRepo.findForStudent(coachingId, courseId, batchId);

        return noticeRepo.findByCoachingIdAndScopeOrderByCreatedAtDesc(
                coachingId,
                com.coachingplatform.backend.enums.NoticeScope.GENERAL);
    }

    // ── PDF View URL ───────────────────────────────────────
    public Object getPdfViewUrl(String coachingId, String pdfId, String studentId) {
        return pdfService.getSecurePdfUrl(coachingId, pdfId, studentId);
    }

    // ── Module status resolve karo ─────────────────────────
    private String resolveModuleStatus(Module m,
                                       String studentId,
                                       boolean currentFound) {
        // Date based unlock
        if (m.getUnlockType() == UnlockType.DATE && m.getUnlockDate() != null) {
            if (LocalDate.now().isBefore(m.getUnlockDate()))
                return "locked";
        }

        // Manual lock
        if (m.isLocked()) return "locked";

        // Pehla unlocked module = current (agar abhi tak current nahi mila)
        if (!currentFound) return "current";

        return "upcoming";
    }
}