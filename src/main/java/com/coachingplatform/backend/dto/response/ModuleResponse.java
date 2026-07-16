package com.coachingplatform.backend.dto.response;

import com.coachingplatform.backend.enums.UnlockType;
import lombok.*;
import java.time.LocalDate;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class ModuleResponse {
    private String id;
    private String name;
    private String description;
    private int orderIndex;
    private UnlockType unlockType;
    private LocalDate unlockDate;
    private boolean locked;
}