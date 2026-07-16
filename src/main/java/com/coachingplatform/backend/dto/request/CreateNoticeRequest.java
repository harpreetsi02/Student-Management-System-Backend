package com.coachingplatform.backend.dto.request;

import com.coachingplatform.backend.enums.NoticeScope;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CreateNoticeRequest {

    @NotBlank private String title;
    @NotBlank private String content;
    private NoticeScope scope = NoticeScope.GENERAL;
    private String scopeId;   // course ya batch ID
}