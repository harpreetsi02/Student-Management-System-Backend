package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.EnrollmentCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface EnrollmentCounterRepository extends JpaRepository<EnrollmentCounter, String> {

    @Query("SELECT c FROM EnrollmentCounter c WHERE c.counterKey = :key")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EnrollmentCounter> findByCounterKeyForUpdate(@Param("key") String key);
}