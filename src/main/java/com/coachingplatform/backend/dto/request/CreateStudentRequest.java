package com.coachingplatform.backend.dto.request;

import com.coachingplatform.backend.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class CreateStudentRequest {

    @NotBlank(message = "Name required")
    private String name;

    @Email @NotBlank(message = "Email required")
    private String email;

    @NotBlank(message = "Phone required")
    private String phone;

    @NotBlank(message = "Password required")
    @Size(min = 6)
    private String password;

    private LocalDate dateOfBirth;
    private Gender gender;
    private String fatherName;
    private String motherName;
    private String alternatePhone;
    private String city;
    private String state;
}