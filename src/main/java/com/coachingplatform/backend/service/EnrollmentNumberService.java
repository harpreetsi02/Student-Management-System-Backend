package com.coachingplatform.backend.service;

import com.coachingplatform.backend.entity.EnrollmentCounter;
import com.coachingplatform.backend.entity.EnrollmentFormat;
import com.coachingplatform.backend.repository.EnrollmentCounterRepository;
import com.coachingplatform.backend.repository.EnrollmentFormatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
@RequiredArgsConstructor
public class EnrollmentNumberService {

    private final EnrollmentCounterRepository counterRepo;
    private final EnrollmentFormatRepository  formatRepo;

    @Transactional
    public String generate(String coachingId, String courseCode) {

        // Format lo — nahi mila toh default use karo
        EnrollmentFormat fmt = formatRepo.findByCoachingId(coachingId)
                .orElse(defaultFormat(coachingId));

        String template = fmt.getTemplate();
        int year  = Year.now().getValue();
        int yy    = year % 100;

        // Counter key build karo
        String counterKey = buildKey(template, coachingId, courseCode, year);

        // Pessimistic lock se counter increment karo
        EnrollmentCounter counter = counterRepo
                .findByCounterKeyForUpdate(counterKey)
                .orElseGet(() -> EnrollmentCounter.builder()
                        .coachingId(coachingId)
                        .counterKey(counterKey)
                        .lastValue(0L)
                        .build());

        long next = counter.getLastValue() + 1;
        counter.setLastValue(next);
        counterRepo.save(counter);

        // Template resolve karo
        String padded = String.format("%0" + fmt.getPaddingLength() + "d", next);

        return template
                .replace("{NUMBER}", padded)
                .replace("{YEAR}",   String.valueOf(year))
                .replace("{YY}",     String.format("%02d", yy))
                .replace("{COURSE}", courseCode != null ? courseCode.toUpperCase() : "");
    }

    private String buildKey(String template, String coachingId,
                            String courseCode, int year) {
        StringBuilder key = new StringBuilder(coachingId);
        if (template.contains("{YEAR}") || template.contains("{YY}"))
            key.append(":").append(year);
        if (template.contains("{COURSE}") && courseCode != null)
            key.append(":").append(courseCode.toLowerCase());
        return key.toString();
    }

    private EnrollmentFormat defaultFormat(String coachingId) {
        EnrollmentFormat f = new EnrollmentFormat();
        f.setCoachingId(coachingId);
        f.setTemplate("{PREFIX}-{NUMBER}");
        f.setPaddingLength(4);
        return f;
    }
}