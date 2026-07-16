package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, String> {

    // Ek din ki batch attendance
    List<Attendance> findByBatchIdAndDate(String batchId, LocalDate date);

    // Student ki attendance ek batch mein
    List<Attendance> findByStudentIdAndBatchId(String studentId, String batchId);

    // Duplicate check
    Optional<Attendance> findByStudentIdAndBatchIdAndDate(
            String studentId, String batchId, LocalDate date);

    // Student ki attendance summary
    @Query("SELECT COUNT(a) FROM Attendance a " +
            "WHERE a.student.id = :studentId " +
            "AND a.batch.id = :batchId " +
            "AND a.present = true")
    long countPresentDays(@Param("studentId") String studentId,
                          @Param("batchId") String batchId);

    @Query("SELECT COUNT(a) FROM Attendance a " +
            "WHERE a.student.id = :studentId " +
            "AND a.batch.id = :batchId")
    long countTotalDays(@Param("studentId") String studentId,
                        @Param("batchId") String batchId);
}