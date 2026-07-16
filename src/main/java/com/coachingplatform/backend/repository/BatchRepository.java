package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, String> {

    List<Batch> findByCourseId(String courseId);

    List<Batch> findByCoachingId(String coachingId);

    Optional<Batch> findByIdAndCoachingId(String id, String coachingId);

    // Teacher ke saare batches
    List<Batch> findByTeacherId(String teacherId);

    // Student kis batch mein hai — enrollment table se baad mein aayega
    // Abhi ke liye teacher_id se nikalo
    @Query("SELECT b FROM Batch b WHERE b.coaching.id = :coachingId")
    List<Batch> findByCoachingIdAll(@Param("coachingId") String coachingId);

    // Student ke batches — direct query
    @Query(value = """
    SELECT b.* FROM batch b
    INNER JOIN enrollment e ON e.batch_id = b.id
    WHERE e.student_id = :studentId
    """, nativeQuery = true)
    List<Batch> findByStudentId(@Param("studentId") String studentId);
}