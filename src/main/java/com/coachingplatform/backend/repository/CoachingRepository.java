package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Coaching;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CoachingRepository extends JpaRepository<Coaching, String> {
    boolean existsByEmail(String email);
    Optional<Coaching> findByEmail(String email);

    @Query("SELECT COUNT(c) FROM Coaching c WHERE c.isActive = true")
    long countActive();
}