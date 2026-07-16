package com.coachingplatform.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class CreateCoachingRequest {

    @NotBlank(message = "Coaching name required")
    private String coachingName;

    @NotBlank(message = "Owner name required")
    private String ownerName;

    @Email @NotBlank(message = "Email required")
    private String email;

    @NotBlank(message = "Phone required")
    private String phone;

    private String address;

    // Admin login ke liye password
    @NotBlank
    @Size(min = 8, message = "Password min 8 characters")
    private String adminPassword;

    // Subscription plan
    private String plan = "BASIC";
}