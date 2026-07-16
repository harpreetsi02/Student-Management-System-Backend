package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.CreateStudentRequest;
import com.coachingplatform.backend.dto.response.StudentResponse;
import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.enums.Role;
import com.coachingplatform.backend.exception.ConflictException;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final AppUserRepository       userRepository;
    private final CoachingRepository      coachingRepository;
    private final PasswordEncoder         passwordEncoder;
    private final EnrollmentNumberService enrollmentNumberService;
    private final ActivityLogService activityLogService;

    private final EnrollmentRepository enrollmentRepo;
    private final CourseRepository courseRepo;
    private final BatchRepository batchRepo;

    // ── Student create ─────────────────────────────────────
    @Transactional
    public StudentResponse createStudent(String coachingId,
                                         CreateStudentRequest req) {

        if (userRepository.existsByEmail(req.getEmail()))
            throw new ConflictException("Email already registered");

        Coaching coaching = coachingRepository.findById(coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Coaching not found"));

        // Enrollment number auto-generate
        String enrollmentNo = enrollmentNumberService.generate(coachingId, null);

        AppUser student = AppUser.builder()
                .coaching(coaching)
                .name(req.getName())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(Role.STUDENT)
                .enrollmentNumber(enrollmentNo)
                .dateOfBirth(req.getDateOfBirth())
                .gender(req.getGender())
                .fatherName(req.getFatherName())
                .motherName(req.getMotherName())
                .alternatePhone(req.getAlternatePhone())
                .city(req.getCity())
                .state(req.getState())
                .isActive(true)
                .build();

        userRepository.save(student);
        activityLogService.log(
                coachingId,
                coachingId,           // actor = coaching admin
                coaching.getName(),
                "STUDENT_CREATED",
                "New student enrolled: " + student.getName() +
                        " (" + enrollmentNo + ")"
        );
        return toResponse(student);
    }

    // ── Students list (coaching ke saare students) ─────────
    public List<StudentResponse> getStudents(String coachingId, String search) {
        if (search != null && !search.isBlank())
            return userRepository
                    .searchStudents(coachingId, search.toLowerCase())
                    .stream().map(this::toResponse).toList();

        return userRepository
                .findByCoachingIdAndRole(coachingId, Role.STUDENT)
                .stream().map(this::toResponse).toList();
    }

    // ── Student by ID ──────────────────────────────────────
    public StudentResponse getStudentById(String coachingId, String studentId) {
        AppUser student = findStudent(coachingId, studentId);
        return toResponse(student);
    }

    // ── Student delete ─────────────────────────────────────
    @Transactional
    public void deleteStudent(String coachingId, String studentId) {
        AppUser student = findStudent(coachingId, studentId);
        userRepository.delete(student);
    }

    // ── Active/Inactive toggle ─────────────────────────────
    @Transactional
    public void toggleStatus(String coachingId, String studentId, boolean active) {
        AppUser student = findStudent(coachingId, studentId);
        student.setActive(active);
        userRepository.save(student);
    }

    // ── Private helpers ────────────────────────────────────
    private AppUser findStudent(String coachingId, String studentId) {
        AppUser user = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (!user.getCoaching().getId().equals(coachingId))
            throw new ResourceNotFoundException("Student not found in this coaching");
        return user;
    }

    private StudentResponse toResponse(AppUser u) {
        return StudentResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .enrollmentNumber(u.getEnrollmentNumber())
                .profileImageUrl(u.getProfileImageUrl())
                .dateOfBirth(u.getDateOfBirth())
                .gender(u.getGender())
                .fatherName(u.getFatherName())
                .motherName(u.getMotherName())
                .city(u.getCity())
                .state(u.getState())
                .isActive(u.isActive())
                .createdAt(u.getCreatedAt())
                .build();
    }

    @Transactional
    public void enrollStudent(String coachingId,
                              String studentId,
                              String courseId,
                              String batchId) {

        if (enrollmentRepo.existsByStudentIdAndCourseId(studentId, courseId))
            throw new ConflictException("Student already enrolled in this course");

        AppUser student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Course course = courseRepo.findByIdAndCoachingId(courseId, coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        Batch batch = batchRepo.findByIdAndCoachingId(batchId, coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found"));

        Enrollment enrollment = Enrollment.builder()
                .coachingId(coachingId)
                .student(student)
                .course(course)
                .batch(batch)
                .build();

        enrollmentRepo.save(enrollment);
    }
}