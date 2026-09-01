package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;

public class ProjectDto {

    public record Request(
            @NotBlank String name,
            String description,
            String location
    ) {
    }

    public record Response(
            Long id,
            String name,
            String description,
            String location,
            String status
    ) {
    }
}
