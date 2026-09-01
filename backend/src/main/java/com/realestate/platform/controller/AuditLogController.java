package com.realestate.platform.controller;

import com.realestate.platform.dto.AuditLogDto;
import com.realestate.platform.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Read-only: no business logic, just projects AuditLog entities to DTOs. */
@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('AUDIT_VIEW')")
    public Page<AuditLogDto> search(@RequestParam String entity, @RequestParam Long entityId, Pageable pageable) {
        return auditLogRepository.findByEntityAndEntityId(entity, entityId, pageable)
                .map(a -> new AuditLogDto(a.getId(), a.getUserId(), a.getEntity(), a.getEntityId(),
                        a.getAction(), a.getOldValue(), a.getNewValue(), a.getCreatedAt()));
    }
}
