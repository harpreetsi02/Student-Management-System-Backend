package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultRepository extends JpaRepository<Result, String> {

    List<Result> findByStudentIdAndCourseId(String studentId, String courseId);

    List<Result> findByCoachingIdAndStudentId(String coachingId, String studentId);
}