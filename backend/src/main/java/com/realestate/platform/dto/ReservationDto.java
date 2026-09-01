package com.realestate.platform.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class ReservationDto {

    public record Request(
            @NotNull Long customerId,
            @NotNull Long unitId,
            Long brokerId,
            @NotNull @Positive BigDecimal reservationAmount
    ) {
    }

    public record Response(
            Long id,
            Long customerId,
            Long unitId,
            Long brokerId,
            OffsetDateTime reservationDate,
            BigDecimal reservationAmount,
            String status
    ) {
    }
}
