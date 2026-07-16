package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.response.PdfResponse;
import com.coachingplatform.backend.entity.Module;
import com.coachingplatform.backend.entity.Pdf;
import com.coachingplatform.backend.entity.StudentPdfAccess;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.AppUserRepository;
import com.coachingplatform.backend.repository.ModuleRepository;
import com.coachingplatform.backend.repository.PdfRepository;
import com.coachingplatform.backend.repository.StudentPdfAccessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final PdfRepository            pdfRepo;
    private final ModuleRepository         moduleRepo;
    private final S3Client                 s3Client;
    private final S3Presigner              s3Presigner;
    private final StudentPdfAccessRepository accessRepo;  // add karo
    private final AppUserRepository userRepo;      // add karo

    @Value("${app.aws.bucket-name}")
    private String bucketName;

    // ── Upload ─────────────────────────────────────────
    @Transactional
    public PdfResponse uploadPdf(String coachingId,
                                 String moduleId,
                                 String title,
                                 MultipartFile file) throws IOException {

        Module module = moduleRepo.findById(moduleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Module not found"));

        String s3Key = "coachings/" + coachingId +
                "/modules/" + moduleId +
                "/pdfs/" + java.util.UUID.randomUUID() + ".pdf";

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(s3Key)
                        .contentType("application/pdf")
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );

        int order = pdfRepo
                .findByModuleIdOrderByUploadOrderAsc(moduleId).size();

        Pdf pdf = Pdf.builder()
                .module(module)
                .coachingId(coachingId)
                .title(title)
                .s3Key(s3Key)
                .fileSize(file.getSize())
                .locked(true)    // ✅ Default LOCKED — admin/teacher explicitly grant access
                .uploadOrder(order)
                .build();

        pdfRepo.save(pdf);
        return toResponse(pdf, null, false);
    }

    // ── Grant access to specific student ──────────────
    @Transactional
    public void grantAccess(String coachingId,
                            String pdfId,
                            String studentId) {
        if (!accessRepo.existsByStudentIdAndPdfId(studentId, pdfId)) {
            StudentPdfAccess access = StudentPdfAccess.builder()
                    .studentId(studentId)
                    .pdfId(pdfId)
                    .coachingId(coachingId)
                    .build();
            accessRepo.save(access);
        }
    }

    // ── Revoke access from specific student ───────────
    @Transactional
    public void revokeAccess(String pdfId, String studentId) {
        accessRepo.deleteByStudentIdAndPdfId(studentId, pdfId);
    }

    // ── Grant access to ALL students in a batch ───────
    @Transactional
    public void grantAccessToBatch(String coachingId,
                                   String pdfId,
                                   List<String> studentIds) {
        studentIds.forEach(studentId ->
                grantAccess(coachingId, pdfId, studentId)
        );
    }

    // ── Secure PDF URL — student ke liye ──────────────
    public PdfResponse getSecurePdfUrl(String coachingId,
                                       String pdfId,
                                       String studentId) {

        Pdf pdf = pdfRepo.findByIdAndCoachingId(pdfId, coachingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("PDF not found"));

        // Student ka access check karo
        boolean hasAccess = accessRepo
                .existsByStudentIdAndPdfId(studentId, pdfId);

        if (!hasAccess)
            throw new IllegalStateException(
                    "You don't have access to this PDF");

        String presignedUrl = generatePresignedUrl(pdf.getS3Key());
        return toResponse(pdf, presignedUrl, true);
    }

    // ── Admin/Teacher — direct URL (no student check) ─
    public PdfResponse getAdminPdfUrl(String coachingId, String pdfId) {
        Pdf pdf = pdfRepo.findByIdAndCoachingId(pdfId, coachingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("PDF not found"));
        String url = generatePresignedUrl(pdf.getS3Key());
        return toResponse(pdf, url, true);
    }

    // ── PDFs list with student access status ──────────
    public List<PdfResponse> getPdfsByModule(String coachingId,
                                             String moduleId,
                                             String studentId) {
        List<Pdf> pdfs = pdfRepo
                .findByModuleIdOrderByUploadOrderAsc(moduleId);

        List<String> pdfIds = pdfs.stream()
                .map(Pdf::getId).toList();

        // Student ke granted PDFs
        List<String> grantedPdfIds = studentId != null
                ? accessRepo.findByStudentIdAndPdfIdIn(studentId, pdfIds)
                .stream()
                .map(StudentPdfAccess::getPdfId)
                .toList()
                : List.of();

        return pdfs.stream()
                .map(p -> toResponse(
                        p, null,
                        studentId == null ||
                                grantedPdfIds.contains(p.getId())
                ))
                .toList();
    }

    // ── Delete PDF ─────────────────────────────────────
    @Transactional
    public void deletePdf(String coachingId, String pdfId) {
        Pdf pdf = pdfRepo.findByIdAndCoachingId(pdfId, coachingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("PDF not found"));

        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(pdf.getS3Key())
                .build());

        pdfRepo.delete(pdf);
    }

    private String generatePresignedUrl(String s3Key) {
        return s3Presigner.presignGetObject(
                GetObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofMinutes(5))
                        .getObjectRequest(GetObjectRequest.builder()
                                .bucket(bucketName)
                                .key(s3Key)
                                .build())
                        .build()
        ).url().toString();
    }

    private PdfResponse toResponse(Pdf p,
                                   String url,
                                   boolean hasAccess) {
        return PdfResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .fileSize(p.getFileSize())
                .locked(!hasAccess)
                .uploadOrder(p.getUploadOrder())
                .viewUrl(url)
                .createdAt(p.getCreatedAt())
                .build();
    }
}