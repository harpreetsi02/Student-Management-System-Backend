package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Pdf;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PdfRepository extends JpaRepository<Pdf, String> {

    List<Pdf> findByModuleIdOrderByUploadOrderAsc(String moduleId);

    Optional<Pdf> findByIdAndCoachingId(String id, String coachingId);
}