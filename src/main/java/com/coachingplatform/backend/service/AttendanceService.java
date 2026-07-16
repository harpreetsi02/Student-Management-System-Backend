package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.MarkAttendanceRequest;
import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository  attendanceRepo;
    private final AppUserRepository     userRepo;
    private final BatchRepository       batchRepo;
    private final EnrollmentRepository  enrollmentRepo;  // ye add karo

    @Transactional
    public void markAttendance(String coachingId,
                               String markedById,
                               MarkAttendanceRequest req) {

        Batch batch = batchRepo.findByIdAndCoachingId(
                        req.getBatchId(), coachingId)
                .orElseThrow(() -> new RuntimeException("Batch not found"));

        List<String> presentIds = req.getPresentStudentIds();

        // ✅ SAHI — sirf is batch ke enrolled students
        List<Enrollment> enrollments = enrollmentRepo
                .findByBatchId(req.getBatchId());

        enrollments.forEach(enrollment -> {
            AppUser student = enrollment.getStudent();

            Attendance att = attendanceRepo
                    .findByStudentIdAndBatchIdAndDate(
                            student.getId(),
                            batch.getId(),
                            req.getDate())
                    .orElse(Attendance.builder()
                            .coachingId(coachingId)
                            .student(student)
                            .batch(batch)
                            .date(req.getDate())
                            .markedBy(markedById)
                            .build());

            att.setPresent(presentIds.contains(student.getId()));
            attendanceRepo.save(att);
        });
    }

    public List<Map<String, Object>> getBatchAttendance(
            String coachingId, String batchId, LocalDate date) {

        // Enrollment se students nikalo — attendance records se nahi
        List<Enrollment> enrollments = enrollmentRepo.findByBatchId(batchId);

        return enrollments.stream().map(e -> {
            AppUser student = e.getStudent();

            // Us date ki attendance dhundho — nahi mili toh absent
            boolean present = attendanceRepo
                    .findByStudentIdAndBatchIdAndDate(
                            student.getId(), batchId, date)
                    .map(Attendance::isPresent)
                    .orElse(false);  // default absent

            Map<String, Object> map = new HashMap<>();
            map.put("studentId",        student.getId());
            map.put("studentName",      student.getName());
            map.put("enrollmentNumber", student.getEnrollmentNumber());
            map.put("present",          present);
            return map;
        }).toList();
    }

    public Map<String, Object> getStudentAttendanceSummary(
            String studentId, String batchId) {

        long present = attendanceRepo.countPresentDays(studentId, batchId);
        long total   = attendanceRepo.countTotalDays(studentId, batchId);
        long absent  = total - present;
        double pct   = total > 0 ? (present * 100.0 / total) : 0;

        List<Map<String, Object>> records =
                attendanceRepo.findByStudentIdAndBatchId(studentId, batchId)
                        .stream()
                        .map(a -> {
                            Map<String, Object> m = new HashMap<>();
                            m.put("date",    a.getDate());
                            m.put("present", a.isPresent());
                            return m;
                        })
                        .toList();

        Map<String, Object> result = new HashMap<>();
        result.put("totalDays",   total);
        result.put("presentDays", present);
        result.put("absentDays",  absent);
        result.put("percentage",  Math.round(pct));
        result.put("records",     records);
        return result;
    }
}