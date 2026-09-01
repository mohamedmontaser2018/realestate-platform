package com.realestate.platform.mapper;

import com.realestate.platform.dto.DocumentDto;
import com.realestate.platform.dto.MaintenanceRequestDto;
import com.realestate.platform.entity.Document;
import com.realestate.platform.entity.MaintenanceRequest;
import org.springframework.stereotype.Component;

@Component
public class OperationsMapper {

    public MaintenanceRequestDto.Response toResponse(MaintenanceRequest m) {
        return new MaintenanceRequestDto.Response(
                m.getId(), m.getUnit().getId(),
                m.getCustomer() != null ? m.getCustomer().getId() : null,
                m.getDescription(), m.getPriority(), m.getStatus());
    }

    public DocumentDto.Response toResponse(Document d) {
        return new DocumentDto.Response(
                d.getId(), d.getEntityType(), d.getEntityId(), d.getFileName(), d.getFilePath(),
                d.getContentType(), d.getStatus());
    }
}
