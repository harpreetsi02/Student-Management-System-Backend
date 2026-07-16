package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, String> {

    List<ActivityLog> findByCoachingIdOrderByCreatedAtDesc(String coachingId);

    List<ActivityLog> findTop50ByOrderByCreatedAtDesc();
}