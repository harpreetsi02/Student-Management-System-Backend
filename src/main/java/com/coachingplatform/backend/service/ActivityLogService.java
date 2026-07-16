package com.coachingplatform.backend.service;

import com.coachingplatform.backend.entity.ActivityLog;
import com.coachingplatform.backend.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository logRepo;

    // Async hai — main thread block nahi hogi
    @Async
    public void log(String coachingId,
                    String actorId,
                    String actorName,
                    String eventType,
                    String description) {

        ActivityLog log = ActivityLog.builder()
                .coachingId(coachingId)
                .actorId(actorId)
                .actorName(actorName)
                .eventType(eventType)
                .description(description)
                .build();

        logRepo.save(log);
    }

    public List<ActivityLog> getCoachingLogs(String coachingId) {
        return logRepo.findByCoachingIdOrderByCreatedAtDesc(coachingId);
    }

    public List<ActivityLog> getAllLogs() {
        return logRepo.findTop50ByOrderByCreatedAtDesc();
    }
}