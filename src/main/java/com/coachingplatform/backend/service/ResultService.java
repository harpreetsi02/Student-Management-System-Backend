package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.AddResultRequest;
import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final ResultRepository  resultRepo;
    private final AppUserRepository userRepo;
    private final CourseRepository  courseRepo;

    @Transactional
    public Map<String, Object> addResult(String coachingId, AddResultRequest req) {

        AppUser student = userRepo.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Course course = courseRepo.findById(req.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Result result = Result.builder()
                .coachingId(coachingId)
                .student(student)
                .course(course)
                .testName(req.getTestName())
                .totalMarks(req.getTotalMarks())
                .obtainedMarks(req.getObtainedMarks())
                .testDate(req.getTestDate())
                .remarks(req.getRemarks())
                .build();

        resultRepo.save(result);
        return toMap(result);
    }

    public List<Map<String, Object>> getStudentResults(
            String coachingId, String studentId) {
        return resultRepo.findByCoachingIdAndStudentId(coachingId, studentId)
                .stream().map(this::toMap).toList();
    }

    private Map<String, Object> toMap(Result r) {
        double pct = r.getTotalMarks().doubleValue() > 0
                ? (r.getObtainedMarks().doubleValue() /
                r.getTotalMarks().doubleValue() * 100)
                : 0;

        return Map.of(
                "id",            r.getId(),
                "testName",      r.getTestName(),
                "totalMarks",    r.getTotalMarks(),
                "obtainedMarks", r.getObtainedMarks(),
                "percentage",    Math.round(pct),
                "testDate",      r.getTestDate(),
                "remarks",       r.getRemarks() != null ? r.getRemarks() : "",
                "courseName",    r.getCourse().getName()
        );
    }
}