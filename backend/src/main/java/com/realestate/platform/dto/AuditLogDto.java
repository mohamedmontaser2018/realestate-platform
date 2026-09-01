package com.realestate.platform.dto;

import java.time.OffsetDateTime;

public record AuditLogDto(
        Long id,
        Long userId,
        String entity,
        Long entityId,
        String action,
        String oldValue,
        String newValue,
        OffsetDateTime createdAt
) {
}
