package com.realestate.platform.controller;

import com.realestate.platform.dto.BuildingDto;
import com.realestate.platform.dto.PhaseDto;
import com.realestate.platform.dto.ProjectDto;
import com.realestate.platform.dto.UnitDto;
import com.realestate.platform.service.ProjectHierarchyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/** No business logic here - everything delegates to ProjectHierarchyService. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProjectHierarchyController {

    private final ProjectHierarchyService service;

    @PostMapping("/projects")
    @PreAuthorize("hasAuthority('PROJECT_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDto.Response createProject(@Valid @RequestBody ProjectDto.Request req) {
        return service.createProject(req);
    }

    @GetMapping("/projects")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public List<ProjectDto.Response> listProjects() {
        return service.listProjects();
    }

    @GetMapping("/projects/{id}")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public ProjectDto.Response getProject(@PathVariable Long id) {
        return service.getProject(id);
    }

    @PostMapping("/phases")
    @PreAuthorize("hasAuthority('PROJECT_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public PhaseDto.Response createPhase(@Valid @RequestBody PhaseDto.Request req) {
        return service.createPhase(req);
    }

    @GetMapping("/projects/{projectId}/phases")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public List<PhaseDto.Response> listPhases(@PathVariable Long projectId) {
        return service.listPhases(projectId);
    }

    @PostMapping("/buildings")
    @PreAuthorize("hasAuthority('PROJECT_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public BuildingDto.Response createBuilding(@Valid @RequestBody BuildingDto.Request req) {
        return service.createBuilding(req);
    }

    @GetMapping("/phases/{phaseId}/buildings")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public List<BuildingDto.Response> listBuildings(@PathVariable Long phaseId) {
        return service.listBuildings(phaseId);
    }

    @PostMapping("/units")
    @PreAuthorize("hasAuthority('PROJECT_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public UnitDto.Response createUnit(@Valid @RequestBody UnitDto.Request req) {
        return service.createUnit(req);
    }

    @GetMapping("/buildings/{buildingId}/units")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public List<UnitDto.Response> listUnits(@PathVariable Long buildingId) {
        return service.listUnits(buildingId);
    }

    @GetMapping("/units/{id}")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public UnitDto.Response getUnit(@PathVariable Long id) {
        return service.getUnit(id);
    }

    @GetMapping("/units/search")
    @PreAuthorize("hasAuthority('PROJECT_VIEW')")
    public List<UnitDto.Response> searchUnits(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return service.searchUnits(status, buildingId, minPrice, maxPrice);
    }
}
