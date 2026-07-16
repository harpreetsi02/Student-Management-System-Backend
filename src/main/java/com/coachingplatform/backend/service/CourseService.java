package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.*;
import com.coachingplatform.backend.dto.response.*;
import com.coachingplatform.backend.entity.*;
import com.coachingplatform.backend.entity.Module;
import com.coachingplatform.backend.exception.*;
import com.coachingplatform.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository  courseRepo;
    private final BatchRepository   batchRepo;
    private final ModuleRepository  moduleRepo;
    private final AppUserRepository userRepo;
    private final CoachingRepository coachingRepo;
    private final ActivityLogService activityLogService;

    // ── Course create ──────────────────────────────────────
    @Transactional
    public CourseResponse createCourse(String coachingId, CreateCourseRequest req) {
        Coaching coaching = coachingRepo.findById(coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Coaching not found"));

        Course course = Course.builder()
                .coaching(coaching)
                .name(req.getName())
                .description(req.getDescription())
                .category(req.getCategory())
                .duration(req.getDuration())
                .totalFees(req.getTotalFees())
                .registrationFees(req.getRegistrationFees())
                .monthlyFees(req.getMonthlyFees())
                .discount(req.getDiscount())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .maxStudents(req.getMaxStudents())
                .status(req.getStatus())
                .certificateAvailable(req.isCertificateAvailable())
                .courseLanguage(req.getCourseLanguage())
                .prerequisites(req.getPrerequisites())
                .shortCode(req.getShortCode())
                .build();

        courseRepo.save(course);
        activityLogService.log(
                coachingId,
                coachingId,
                coaching.getName(),
                "COURSE_CREATED",
                "New course created: " + course.getName()
        );
        return toResponse(course);
    }

    // ── All courses ────────────────────────────────────────
    public List<CourseResponse> getCourses(String coachingId, String search) {
        List<Course> courses = (search != null && !search.isBlank())
                ? courseRepo.searchByName(coachingId, search.toLowerCase())
                : courseRepo.findByCoachingId(coachingId);

        return courses.stream().map(this::toResponse).toList();
    }

    // ── Single course ──────────────────────────────────────
    public CourseResponse getCourseById(String coachingId, String courseId) {
        return toResponse(findCourse(coachingId, courseId));
    }

    // ── Course delete ──────────────────────────────────────
    @Transactional
    public void deleteCourse(String coachingId, String courseId) {
        Course course = findCourse(coachingId, courseId);
        courseRepo.delete(course);
    }

    // ── Batch create ───────────────────────────────────────
    @Transactional
    public BatchResponse createBatch(String coachingId, CreateBatchRequest req) {
        Coaching coaching = coachingRepo.findById(coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Coaching not found"));

        Course course = findCourse(coachingId, req.getCourseId());

        AppUser teacher = null;
        if (req.getTeacherId() != null) {
            teacher = userRepo.findById(req.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        }

        Batch batch = Batch.builder()
                .coaching(coaching)
                .course(course)
                .teacher(teacher)
                .name(req.getName())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .active(true)
                .build();

        batchRepo.save(batch);
        return toBatchResponse(batch);
    }

    // ── Batches by course ──────────────────────────────────
    public List<BatchResponse> getBatchesByCourse(String courseId) {
        return batchRepo.findByCourseId(courseId)
                .stream().map(this::toBatchResponse).toList();
    }

    // ── Module create ──────────────────────────────────────
    @Transactional
    public ModuleResponse createModule(String coachingId,
                                       String courseId,
                                       CreateModuleRequest req) {
        findCourse(coachingId, courseId); // scope check

        // Order index — last module ke baad lagao
        List<Module> existing = moduleRepo.findByCourseIdOrderByOrderIndexAsc(courseId);
        int nextIndex = existing.isEmpty() ? 0 : existing.size();

        Module module = Module.builder()
                .course(Course.builder().id(courseId).build())
                .name(req.getName())
                .description(req.getDescription())
                .orderIndex(nextIndex)
                .unlockType(req.getUnlockType())
                .unlockDate(req.getUnlockDate())
                .locked(req.isLocked())
                .build();

        moduleRepo.save(module);
        return toModuleResponse(module);
    }

    // ── Modules list ───────────────────────────────────────
    public List<ModuleResponse> getModules(String coachingId, String courseId) {
        findCourse(coachingId, courseId);
        return moduleRepo.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream().map(this::toModuleResponse).toList();
    }

    // ── Reorder modules ────────────────────────────────────
    @Transactional
    public void reorderModules(String coachingId,
                               String courseId,
                               ReorderModulesRequest req) {
        findCourse(coachingId, courseId);
        req.getModules().forEach(m ->
                moduleRepo.updateOrderIndex(m.getId(), m.getOrderIndex()));
    }

    // ── Module delete ──────────────────────────────────────
    @Transactional
    public void deleteModule(String coachingId, String courseId, String moduleId) {
        findCourse(coachingId, courseId);
        Module module = moduleRepo.findByIdAndCourseId(moduleId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));
        moduleRepo.delete(module);
    }

    // ── Private helpers ────────────────────────────────────
    private Course findCourse(String coachingId, String courseId) {
        return courseRepo.findByIdAndCoachingId(courseId, coachingId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    private CourseResponse toResponse(Course c) {
        return CourseResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .description(c.getDescription())
                .thumbnailUrl(c.getThumbnailUrl())
                .category(c.getCategory())
                .duration(c.getDuration())
                .totalFees(c.getTotalFees())
                .registrationFees(c.getRegistrationFees())
                .monthlyFees(c.getMonthlyFees())
                .discount(c.getDiscount())
                .startDate(c.getStartDate())
                .endDate(c.getEndDate())
                .maxStudents(c.getMaxStudents())
                .status(c.getStatus())
                .certificateAvailable(c.isCertificateAvailable())
                .courseLanguage(c.getCourseLanguage())
                .prerequisites(c.getPrerequisites())
                .shortCode(c.getShortCode())
                .totalBatches(batchRepo.findByCourseId(c.getId()).size())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private BatchResponse toBatchResponse(Batch b) {
        return BatchResponse.builder()
                .id(b.getId())
                .name(b.getName())
                .courseId(b.getCourse().getId())
                .courseName(b.getCourse().getName())
                .teacherId(b.getTeacher() != null ? b.getTeacher().getId() : null)
                .teacherName(b.getTeacher() != null ? b.getTeacher().getName() : null)
                .startTime(b.getStartTime())
                .endTime(b.getEndTime())
                .active(b.isActive())
                .build();
    }

    private ModuleResponse toModuleResponse(Module m) {
        return ModuleResponse.builder()
                .id(m.getId())
                .name(m.getName())
                .description(m.getDescription())
                .orderIndex(m.getOrderIndex())
                .unlockType(m.getUnlockType())
                .unlockDate(m.getUnlockDate())
                .locked(m.isLocked())
                .build();
    }
}