package com.realestate.platform.controller;

import com.realestate.platform.dto.DocumentDto;
import com.realestate.platform.dto.MaintenanceRequestDto;
import com.realestate.platform.service.OperationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperationsController {

    private final OperationsService service;

    @PostMapping("/maintenance-requests")
    @PreAuthorize("hasAuthority('MAINTENANCE_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceRequestDto.Response createMaintenanceRequest(@Valid @RequestBody MaintenanceRequestDto.Request req) {
        return service.createMaintenanceRequest(req);
    }

    @GetMapping("/maintenance-requests")
    @PreAuthorize("hasAuthority('MAINTENANCE_MANAGE')")
    public List<MaintenanceRequestDto.Response> listMaintenanceRequests() {
        return service.listMaintenanceRequests();
    }

    @PostMapping("/documents")
    @PreAuthorize("hasAuthority('DOCUMENT_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto.Response createDocument(@Valid @RequestBody DocumentDto.Request req) {
        return service.createDocument(req);
    }

    @GetMapping("/documents")
    @PreAuthorize("hasAuthority('DOCUMENT_MANAGE')")
    public List<DocumentDto.Response> listDocuments() {
        return service.listDocuments();
    }
}
