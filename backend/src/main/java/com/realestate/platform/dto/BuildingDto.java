package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BuildingDto {

    public record Request(
            @NotNull Long phaseId,
            @NotBlank String name
    ) {
    }

    public record Response(
            Long id,
            Long phaseId,
            String name,
            String status
    ) {
    }
}
