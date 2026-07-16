package com.coachingplatform.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class UpdateCoachingProfileRequest {

    @NotBlank(message = "Coaching name required")
    private String coachingName;

    @NotBlank(message = "Owner name required")
    private String ownerName;

    @Email @NotBlank
    private String email;

    private String phone;
    private String address;
    private String aboutUs;
    private String websiteUrl;
}