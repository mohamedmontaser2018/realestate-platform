package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class PaymentDto {

    public record Request(
            @NotNull Long installmentId,
            @NotNull @Positive BigDecimal amount,
            @NotBlank String paymentMethod,
            String referenceNumber
    ) {
    }

    public record Response(
            Long id,
            Long installmentId,
            OffsetDateTime paymentDate,
            BigDecimal amount,
            String paymentMethod,
            String referenceNumber
    ) {
    }
}
