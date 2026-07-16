package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.FeesPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface FeesPaymentRepository extends JpaRepository<FeesPayment, String> {

    List<FeesPayment> findByStudentIdAndCourseId(String studentId, String courseId);

    List<FeesPayment> findByCoachingIdAndStudentId(String coachingId, String studentId);

    List<FeesPayment> findTop5ByCoachingIdOrderByCreatedAtDesc(
            String coachingId
    );

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM FeesPayment f " +
            "WHERE f.student.id = :studentId AND f.course.id = :courseId")
    BigDecimal totalPaidByStudentAndCourse(@Param("studentId") String studentId,
                                           @Param("courseId") String courseId);
}