package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.CreateCoachingRequest;
import com.coachingplatform.backend.dto.request.UpdateCoachingProfileRequest;
import com.coachingplatform.backend.dto.response.CoachingResponse;
import com.coachingplatform.backend.dto.response.PlatformAnalyticsResponse;
import com.coachingplatform.backend.entity.AppUser;
import com.coachingplatform.backend.entity.Coaching;
import com.coachingplatform.backend.enums.Role;
import com.coachingplatform.backend.exception.ConflictException;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.AppUserRepository;
import com.coachingplatform.backend.repository.CoachingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CoachingService {

    private final CoachingRepository coachingRepository;
    private final AppUserRepository  userRepository;
    private final PasswordEncoder    passwordEncoder;

    // ── Coaching create + Admin account auto-create ────────
    @Transactional
    public CoachingResponse createCoaching(CreateCoachingRequest req) {

        // Duplicate email check
        if (coachingRepository.existsByEmail(req.getEmail()))
            throw new ConflictException("Coaching with this email already exists");

        if (userRepository.existsByEmail(req.getEmail()))
            throw new ConflictException("User with this email already exists");

        // Coaching save karo
        Coaching coaching = Coaching.builder()
                .name(req.getCoachingName())
                .ownerName(req.getOwnerName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .address(req.getAddress())
                .plan(req.getPlan())
                .isActive(true)
                .build();

        coachingRepository.save(coaching);

        // Coaching Admin user auto-create karo
        AppUser admin = AppUser.builder()
                .coaching(coaching)
                .name(req.getOwnerName())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getAdminPassword()))
                .phone(req.getPhone())
                .role(Role.COACHING_ADMIN)
                .isActive(true)
                .build();

        userRepository.save(admin);

        return toResponse(coaching, 0, 0, 0);
    }

    // ── Sab coachings list ─────────────────────────────────
    public List<CoachingResponse> getAllCoachings() {
        return coachingRepository.findAll()
                .stream()
                .map(c -> toResponse(c,
                        userRepository.countByCoachingIdAndRole(c.getId(), Role.STUDENT),
                        userRepository.countByCoachingIdAndRole(c.getId(), Role.TEACHER),
                        0L))
                .toList();
    }

    // ── Ek coaching detail ─────────────────────────────────
    public CoachingResponse getCoachingById(String id) {
        Coaching coaching = findById(id);
        return toResponse(coaching,
                userRepository.countByCoachingIdAndRole(id, Role.STUDENT),
                userRepository.countByCoachingIdAndRole(id, Role.TEACHER),
                0L);
    }

    // ── Activate / Deactivate ──────────────────────────────
    @Transactional
    public void updateStatus(String id, boolean active) {
        Coaching coaching = findById(id);
        coaching.setActive(active);
        coachingRepository.save(coaching);
    }

    @Transactional
    public CoachingResponse updateProfile(String coachingId,
                                          UpdateCoachingProfileRequest req) {
        Coaching coaching = findById(coachingId);
        coaching.setName(req.getCoachingName());
        coaching.setOwnerName(req.getOwnerName());
        coaching.setEmail(req.getEmail());
        coaching.setPhone(req.getPhone());
        coaching.setAddress(req.getAddress());
        coaching.setAboutUs(req.getAboutUs());
        coaching.setWebsiteUrl(req.getWebsiteUrl());
        coachingRepository.save(coaching);
        return toResponse(coaching, 0, 0, 0);
    }

    // ── Platform Analytics ─────────────────────────────────
    public PlatformAnalyticsResponse getAnalytics() {
        long totalCoachings   = coachingRepository.count();
        long activeCoachings  = coachingRepository.countActive();
        long totalStudents    = userRepository.countByRole(Role.STUDENT);
        long totalTeachers    = userRepository.countByRole(Role.TEACHER);

        return PlatformAnalyticsResponse.builder()
                .totalCoachings(totalCoachings)
                .activeCoachings(activeCoachings)
                .inactiveCoachings(totalCoachings - activeCoachings)
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .totalCourses(0L)   // Course module baad mein aayega
                .build();
    }

    // ── Private helpers ────────────────────────────────────
    private Coaching findById(String id) {
        return coachingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coaching not found"));
    }

    private CoachingResponse toResponse(Coaching c,
                                        long students,
                                        long teachers,
                                        long courses) {
        return CoachingResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .logoUrl(c.getLogoUrl())
                .ownerName(c.getOwnerName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .address(c.getAddress())
                .plan(c.getPlan())
                .isActive(c.isActive())
                .createdAt(c.getCreatedAt())
                .totalStudents(students)
                .totalTeachers(teachers)
                .totalCourses(courses)
                .build();
    }
}