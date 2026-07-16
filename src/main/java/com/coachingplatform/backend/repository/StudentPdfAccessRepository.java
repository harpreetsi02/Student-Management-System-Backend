package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.StudentPdfAccess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentPdfAccessRepository
        extends JpaRepository<StudentPdfAccess, String> {

    boolean existsByStudentIdAndPdfId(String studentId, String pdfId);

    void deleteByStudentIdAndPdfId(String studentId, String pdfId);

    List<StudentPdfAccess> findByStudentId(String studentId);

    // Ek module ke saare PDFs mein se student ka access
    List<StudentPdfAccess> findByStudentIdAndPdfIdIn(
            String studentId, List<String> pdfIds
    );

    List<StudentPdfAccess> findByPdfId(String pdfId);
}