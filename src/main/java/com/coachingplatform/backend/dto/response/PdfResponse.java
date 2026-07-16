package com.coachingplatform.backend.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class PdfResponse {
    private String id;
    private String title;
    private long fileSize;
    private boolean locked;
    private int uploadOrder;
    private String viewUrl;     // 5 min pre-signed URL — sirf view endpoint pe
    private LocalDateTime createdAt;
}