package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class UnitDto {

    public record Request(
            @NotNull Long buildingId,
            @NotBlank String unitNumber,
            String unitType,
            BigDecimal area,
            Integer floor,
            @NotNull @Positive BigDecimal price
    ) {
    }

    public record Response(
            Long id,
            Long buildingId,
            String unitNumber,
            String unitType,
            BigDecimal area,
            Integer floor,
            BigDecimal price,
            String status
    ) {
    }
}
