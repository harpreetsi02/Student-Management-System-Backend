package com.coachingplatform.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;

@Getter
public class CreateTeacherRequest {

    @NotBlank(message = "Name required")
    private String name;

    @Email @NotBlank(message = "Email required")
    private String email;

    @NotBlank(message = "Phone required")
    private String phone;

    @NotBlank(message = "Password required")
    @Size(min = 6)
    private String password;

    private String subject;     // specialization
    private String city;
    private String state;
}