package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Notice;
import com.coachingplatform.backend.enums.NoticeScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, String> {

    // General notices
    List<Notice> findByCoachingIdAndScopeOrderByCreatedAtDesc(
            String coachingId, NoticeScope scope);

    // Student ke liye — general + uske course + uske batch
    @Query("""
        SELECT n FROM Notice n
        WHERE n.coachingId = :coachingId
        AND (
            n.scope = 'GENERAL'
            OR (n.scope = 'COURSE' AND n.scopeId = :courseId)
            OR (n.scope = 'BATCH'  AND n.scopeId = :batchId)
        )
        ORDER BY n.createdAt DESC
        """)
    List<Notice> findForStudent(@Param("coachingId") String coachingId,
                                @Param("courseId")   String courseId,
                                @Param("batchId")    String batchId);
}