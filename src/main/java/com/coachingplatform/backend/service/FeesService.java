package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.AddFeesRequest;
import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FeesService {

    private final FeesPaymentRepository feesRepo;
    private final AppUserRepository     userRepo;
    private final CourseRepository      courseRepo;

    // ── Payment add karo ───────────────────────────────────
    @Transactional
    public Map<String, Object> addPayment(String coachingId, AddFeesRequest req) {

        AppUser student = userRepo.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Course course = courseRepo.findById(req.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        FeesPayment payment = FeesPayment.builder()
                .coachingId(coachingId)
                .student(student)
                .course(course)
                .amount(req.getAmount())
                .paymentType(req.getPaymentType())
                .paymentDate(req.getPaymentDate())
                .remarks(req.getRemarks())
                .build();

        feesRepo.save(payment);
        return getFeesSummary(coachingId, req.getStudentId(), req.getCourseId());
    }

    // ── Fees summary ───────────────────────────────────────
    public Map<String, Object> getFeesSummary(String coachingId,
                                              String studentId,
                                              String courseId) {

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        BigDecimal totalFees = course.getTotalFees();
        BigDecimal paid      = feesRepo.totalPaidByStudentAndCourse(studentId, courseId);
        BigDecimal due       = totalFees.subtract(paid);

        List<FeesPayment> history =
                feesRepo.findByStudentIdAndCourseId(studentId, courseId);

        return Map.of(
                "totalFees",      totalFees,
                "paidAmount",     paid,
                "dueAmount",      due.compareTo(BigDecimal.ZERO) < 0
                        ? BigDecimal.ZERO : due,
                "paymentHistory", history.stream().map(p -> Map.of(
                        "id",          p.getId(),
                        "amount",      p.getAmount(),
                        "type",        p.getPaymentType(),
                        "date",        p.getPaymentDate(),
                        "remarks",     p.getRemarks() != null ? p.getRemarks() : ""
                )).toList()
        );
    }
}