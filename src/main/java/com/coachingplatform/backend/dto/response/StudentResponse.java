package com.coachingplatform.backend.dto.response;

import com.coachingplatform.backend.enums.Gender;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Builder @AllArgsConstructor @NoArgsConstructor
public class StudentResponse {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String enrollmentNumber;
    private String profileImageUrl;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String fatherName;
    private String motherName;
    private String city;
    private String state;
    private boolean isActive;
    private LocalDateTime createdAt;
}