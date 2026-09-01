package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PhaseDto {

    public record Request(
            @NotNull Long projectId,
            @NotBlank String name
    ) {
    }

    public record Response(
            Long id,
            Long projectId,
            String name,
            String status
    ) {
    }
}
