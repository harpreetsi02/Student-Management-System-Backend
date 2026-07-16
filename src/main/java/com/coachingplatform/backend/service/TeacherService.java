package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.CreateTeacherRequest;
import com.coachingplatform.backend.dto.response.TeacherResponse;
import com.coachingplatform.backend.entity.AppUser;
import com.coachingplatform.backend.entity.Coaching;
import com.coachingplatform.backend.enums.Role;
import com.coachingplatform.backend.exception.ConflictException;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.AppUserRepository;
import com.coachingplatform.backend.repository.BatchRepository;
import com.coachingplatform.backend.repository.CoachingRepository;
import com.coachingplatform.backend.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final AppUserRepository  userRepo;
    private final CoachingRepository coachingRepo;
    private final CourseRepository   courseRepo;
    private final BatchRepository    batchRepo;
    private final PasswordEncoder    passwordEncoder;

    // ── Teacher create ─────────────────────────────────────
    @Transactional
    public TeacherResponse createTeacher(String coachingId,
                                         CreateTeacherRequest req) {

        if (userRepo.existsByEmail(req.getEmail()))
            throw new ConflictException("Email already registered");

        Coaching coaching = coachingRepo.findById(coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Coaching not found"));

        AppUser teacher = AppUser.builder()
                .coaching(coaching)
                .name(req.getName())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(Role.TEACHER)
                .subject(req.getSubject())
                .city(req.getCity())
                .state(req.getState())
                .isActive(true)
                .build();

        userRepo.save(teacher);
        return toResponse(teacher);
    }

    // ── All teachers ───────────────────────────────────────
    public List<TeacherResponse> getTeachers(String coachingId, String search) {
        if (search != null && !search.isBlank())
            return userRepo.searchTeachers(coachingId, search.toLowerCase())
                    .stream().map(this::toResponse).toList();

        return userRepo.findByCoachingIdAndRole(coachingId, Role.TEACHER)
                .stream().map(this::toResponse).toList();
    }

    // ── Single teacher ─────────────────────────────────────
    public TeacherResponse getTeacherById(String coachingId, String teacherId) {
        return toResponse(findTeacher(coachingId, teacherId));
    }

    // ── Teacher delete ─────────────────────────────────────
    @Transactional
    public void deleteTeacher(String coachingId, String teacherId) {
        AppUser teacher = findTeacher(coachingId, teacherId);
        userRepo.delete(teacher);
    }

    // ── Toggle active status ───────────────────────────────
    @Transactional
    public void toggleStatus(String coachingId, String teacherId, boolean active) {
        AppUser teacher = findTeacher(coachingId, teacherId);
        teacher.setActive(active);
        userRepo.save(teacher);
    }

    // ── Private helpers ────────────────────────────────────
    private AppUser findTeacher(String coachingId, String teacherId) {
        AppUser user = userRepo.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        if (!user.getCoaching().getId().equals(coachingId))
            throw new ResourceNotFoundException("Teacher not found in this coaching");
        if (user.getRole() != Role.TEACHER)
            throw new ResourceNotFoundException("User is not a teacher");
        return user;
    }

    private TeacherResponse toResponse(AppUser u) {

        // Teacher ke assigned courses (batch se nikalo)
        List<String> courses = batchRepo.findByTeacherId(u.getId())
                .stream()
                .map(b -> b.getCourse().getName())
                .distinct()
                .toList();

        // Teacher ke assigned batches
        List<String> batches = batchRepo.findByTeacherId(u.getId())
                .stream()
                .map(b -> b.getName())
                .toList();

        return TeacherResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .subject(u.getSubject())
                .city(u.getCity())
                .state(u.getState())
                .active(u.isActive())
                .createdAt(u.getCreatedAt())
                .assignedCourses(courses)
                .assignedBatches(batches)
                .build();
    }
}