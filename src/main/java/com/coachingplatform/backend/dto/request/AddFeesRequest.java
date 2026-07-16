package com.coachingplatform.backend.dto.request;

import com.coachingplatform.backend.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
public class AddFeesRequest {

    @NotNull private String studentId;
    @NotNull private String courseId;
    @NotNull private BigDecimal amount;
    @NotNull private PaymentType paymentType;
    @NotNull private LocalDate paymentDate;
    private String remarks;
}