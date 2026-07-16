package com.coachingplatform.backend.dto.request;

import com.coachingplatform.backend.enums.UnlockType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class CreateModuleRequest {

    @NotBlank(message = "Module name required")
    private String name;

    private String description;
    private UnlockType unlockType = UnlockType.MANUAL;
    private LocalDate unlockDate;
    private boolean locked = true;
}