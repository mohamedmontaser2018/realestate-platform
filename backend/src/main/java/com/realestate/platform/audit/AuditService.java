package com.realestate.platform.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.realestate.platform.entity.AuditLog;
import com.realestate.platform.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    /**
     * Records an audit entry. Runs in its own REQUIRES_NEW transaction so an
     * audit-serialization hiccup never rolls back the business transaction
     * it is describing, and so the audit row commits even if the caller's
     * transaction is only about to commit (used for pre-image capture).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Long userId, String entity, Long entityId, String action, Object oldValue, Object newValue) {
        AuditLog logEntry = new AuditLog();
        logEntry.setUserId(userId);
        logEntry.setEntity(entity);
        logEntry.setEntityId(entityId);
        logEntry.setAction(action);
        logEntry.setOldValue(toJson(oldValue));
        logEntry.setNewValue(toJson(newValue));
        auditLogRepository.save(logEntry);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }
}
