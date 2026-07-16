package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.EnrollmentFormat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EnrollmentFormatRepository extends JpaRepository<EnrollmentFormat, String> {
    Optional<EnrollmentFormat> findByCoachingId(String coachingId);
}