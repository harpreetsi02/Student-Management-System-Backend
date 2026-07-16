package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, String> {

    List<Course> findByCoachingId(String coachingId);

    Optional<Course> findByIdAndCoachingId(String id, String coachingId);

    long countByCoachingId(String coachingId);

    @Query("SELECT c FROM Course c WHERE c.coaching.id = :coachingId " +
            "AND LOWER(c.name) LIKE %:q%")
    List<Course> searchByName(@Param("coachingId") String coachingId,
                              @Param("q") String q);
}