package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DocumentDto {

    public record Request(
            @NotBlank String entityType,
            @NotNull Long entityId,
            @NotBlank String fileName,
            @NotBlank String filePath,
            String contentType
    ) {
    }

    public record Response(
            Long id,
            String entityType,
            Long entityId,
            String fileName,
            String filePath,
            String contentType,
            String status
    ) {
    }
}
