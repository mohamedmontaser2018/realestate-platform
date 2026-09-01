package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.DocumentDto;
import com.realestate.platform.dto.MaintenanceRequestDto;
import com.realestate.platform.entity.Document;
import com.realestate.platform.entity.MaintenanceRequest;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.mapper.OperationsMapper;
import com.realestate.platform.repository.CustomerRepository;
import com.realestate.platform.repository.DocumentRepository;
import com.realestate.platform.repository.MaintenanceRequestRepository;
import com.realestate.platform.repository.UnitRepository;
import com.realestate.platform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OperationsService {

    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final DocumentRepository documentRepository;
    private final UnitRepository unitRepository;
    private final CustomerRepository customerRepository;
    private final OperationsMapper mapper;
    private final AuditService auditService;

    public MaintenanceRequestDto.Response createMaintenanceRequest(MaintenanceRequestDto.Request req) {
        var unit = unitRepository.findById(req.unitId())
                .orElseThrow(() -> new ResourceNotFoundException("Unit " + req.unitId() + " not found"));
        MaintenanceRequest m = new MaintenanceRequest();
        m.setStatus("OPEN");
        m.setUnit(unit);
        if (req.customerId() != null) {
            m.setCustomer(customerRepository.findById(req.customerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer " + req.customerId() + " not found")));
        }
        m.setDescription(req.description());
        m.setPriority(req.priority() != null ? req.priority() : "MEDIUM");
        m.setCreatedBy(SecurityUtils.currentUserId());
        m.setUpdatedBy(SecurityUtils.currentUserId());
        m = maintenanceRequestRepository.save(m);
        auditService.log(SecurityUtils.currentUserId(), "maintenance_requests", m.getId(), "CREATE", null, req);
        return mapper.toResponse(m);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto.Response> listMaintenanceRequests() {
        return maintenanceRequestRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    public DocumentDto.Response createDocument(DocumentDto.Request req) {
        Document d = new Document();
        d.setStatus("ACTIVE");
        d.setEntityType(req.entityType());
        d.setEntityId(req.entityId());
        d.setFileName(req.fileName());
        d.setFilePath(req.filePath());
        d.setContentType(req.contentType());
        d.setUploadedBy(SecurityUtils.currentUserId());
        d.setCreatedBy(SecurityUtils.currentUserId());
        d.setUpdatedBy(SecurityUtils.currentUserId());
        d = documentRepository.save(d);
        auditService.log(SecurityUtils.currentUserId(), "documents", d.getId(), "CREATE", null, req);
        return mapper.toResponse(d);
    }

    @Transactional(readOnly = true)
    public List<DocumentDto.Response> listDocuments() {
        return documentRepository.findAll().stream().map(mapper::toResponse).toList();
    }
}
