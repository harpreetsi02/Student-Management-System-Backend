package com.coachingplatform.backend.controller;

import com.coachingplatform.backend.dto.response.PdfResponse;
import com.coachingplatform.backend.repository.EnrollmentRepository;
import com.coachingplatform.backend.service.PdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pdfs")
@RequiredArgsConstructor
public class PdfController {

    private final PdfService     pdfService;
    private final EnrollmentRepository enrollmentRepo;

    private String getCoachingId(Authentication auth) {
        return (String) auth.getDetails();
    }

    private String getUserId(Authentication auth) {
        return (String) auth.getPrincipal();
    }

    // ── Upload ─────────────────────────────────────────
    @PostMapping(value = "/modules/{moduleId}/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<PdfResponse> upload(
            Authentication auth,
            @PathVariable String moduleId,
            @RequestParam String title,
            @RequestParam MultipartFile file) throws IOException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pdfService.uploadPdf(
                        getCoachingId(auth), moduleId, title, file));
    }

    // ── Module PDFs list (Admin/Teacher) ───────────────
    @GetMapping("/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<List<PdfResponse>> getPdfs(
            Authentication auth,
            @PathVariable String moduleId) {
        return ResponseEntity.ok(
                pdfService.getPdfsByModule(
                        getCoachingId(auth), moduleId, null));
    }

    // ── Module PDFs list (Student) ─────────────────────
    @GetMapping("/student/modules/{moduleId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<PdfResponse>> getStudentPdfs(
            Authentication auth,
            @PathVariable String moduleId) {
        return ResponseEntity.ok(
                pdfService.getPdfsByModule(
                        getCoachingId(auth),
                        moduleId,
                        getUserId(auth)));
    }

    // ── View URL (Admin/Teacher) ───────────────────────
    @GetMapping("/{pdfId}/view")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<PdfResponse> getAdminViewUrl(
            Authentication auth,
            @PathVariable String pdfId) {
        return ResponseEntity.ok(
                pdfService.getAdminPdfUrl(
                        getCoachingId(auth), pdfId));
    }

    // ── View URL (Student) ─────────────────────────────
    @GetMapping("/student/{pdfId}/view")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<PdfResponse> getStudentViewUrl(
            Authentication auth,
            @PathVariable String pdfId) {
        return ResponseEntity.ok(
                pdfService.getSecurePdfUrl(
                        getCoachingId(auth),
                        pdfId,
                        getUserId(auth)));
    }

    // ── Grant access to student ────────────────────────
    @PostMapping("/{pdfId}/grant/{studentId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<?> grantAccess(
            Authentication auth,
            @PathVariable String pdfId,
            @PathVariable String studentId) {
        pdfService.grantAccess(getCoachingId(auth), pdfId, studentId);
        return ResponseEntity.ok(
                Map.of("message", "Access granted"));
    }

    // ── Revoke access from student ─────────────────────
    @DeleteMapping("/{pdfId}/revoke/{studentId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<?> revokeAccess(
            Authentication auth,
            @PathVariable String pdfId,
            @PathVariable String studentId) {
        pdfService.revokeAccess(pdfId, studentId);
        return ResponseEntity.ok(
                Map.of("message", "Access revoked"));
    }

    // ── Grant to entire batch ──────────────────────────
    @PostMapping("/{pdfId}/grant-batch/{batchId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<?> grantToBatch(
            Authentication auth,
            @PathVariable String pdfId,
            @PathVariable String batchId) {

        List<String> studentIds = enrollmentRepo
                .findByBatchId(batchId)
                .stream()
                .map(e -> e.getStudent().getId())
                .toList();

        pdfService.grantAccessToBatch(
                getCoachingId(auth), pdfId, studentIds);

        return ResponseEntity.ok(Map.of(
                "message", studentIds.size() + " students granted access"));
    }

    // ── Delete PDF ─────────────────────────────────────
    @DeleteMapping("/{pdfId}")
    @PreAuthorize("hasAnyRole('COACHING_ADMIN','TEACHER')")
    public ResponseEntity<?> delete(
            Authentication auth,
            @PathVariable String pdfId) {
        pdfService.deletePdf(getCoachingId(auth), pdfId);
        return ResponseEntity.ok(Map.of("message", "PDF deleted"));
    }
}