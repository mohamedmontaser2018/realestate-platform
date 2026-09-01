package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MaintenanceRequestDto {

    public record Request(
            @NotNull Long unitId,
            Long customerId,
            @NotBlank String description,
            String priority
    ) {
    }

    public record Response(
            Long id,
            Long unitId,
            Long customerId,
            String description,
            String priority,
            String status
    ) {
    }
}
