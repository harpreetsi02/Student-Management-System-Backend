package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.CreateNoticeRequest;
import com.coachingplatform.backend.entity.Notice;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.NoticeRepository;
import com.coachingplatform.backend.enums.NoticeScope;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final NoticeRepository noticeRepo;

    @Transactional
    public Notice createNotice(String coachingId,
                               String createdById,
                               CreateNoticeRequest req) {
        Notice notice = Notice.builder()
                .coachingId(coachingId)
                .title(req.getTitle())
                .content(req.getContent())
                .scope(req.getScope())
                .scopeId(req.getScopeId())
                .createdBy(createdById)
                .build();

        return noticeRepo.save(notice);
    }

    public List<Notice> getGeneralNotices(String coachingId) {
        return noticeRepo.findByCoachingIdAndScopeOrderByCreatedAtDesc(
                coachingId, NoticeScope.GENERAL);
    }

    public List<Notice> getNoticesForStudent(String coachingId,
                                             String courseId,
                                             String batchId) {
        return noticeRepo.findForStudent(coachingId, courseId, batchId);
    }

    @Transactional
    public void deleteNotice(String coachingId, String noticeId) {
        Notice notice = noticeRepo.findById(noticeId)
                .orElseThrow(() -> new ResourceNotFoundException("Notice not found"));
        if (!notice.getCoachingId().equals(coachingId))
            throw new ResourceNotFoundException("Notice not found");
        noticeRepo.delete(notice);
    }
}