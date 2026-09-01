package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.BuildingDto;
import com.realestate.platform.dto.PhaseDto;
import com.realestate.platform.dto.ProjectDto;
import com.realestate.platform.dto.UnitDto;
import com.realestate.platform.entity.Building;
import com.realestate.platform.entity.Phase;
import com.realestate.platform.entity.RealEstateProject;
import com.realestate.platform.entity.Unit;
import com.realestate.platform.entity.UnitStatus;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.mapper.ProjectMapper;
import com.realestate.platform.repository.BuildingRepository;
import com.realestate.platform.repository.PhaseRepository;
import com.realestate.platform.repository.RealEstateProjectRepository;
import com.realestate.platform.repository.UnitRepository;
import com.realestate.platform.security.SecurityUtils;
import com.realestate.platform.specification.UnitSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectHierarchyService {

    private final RealEstateProjectRepository projectRepository;
    private final PhaseRepository phaseRepository;
    private final BuildingRepository buildingRepository;
    private final UnitRepository unitRepository;
    private final ProjectMapper mapper;
    private final AuditService auditService;

    // ---- Projects ----
    public ProjectDto.Response createProject(ProjectDto.Request req) {
        RealEstateProject p = new RealEstateProject();
        p.setStatus("ACTIVE");
        p.setName(req.name());
        p.setDescription(req.description());
        p.setLocation(req.location());
        p.setCreatedBy(SecurityUtils.currentUserId());
        p.setUpdatedBy(SecurityUtils.currentUserId());
        p = projectRepository.save(p);
        auditService.log(SecurityUtils.currentUserId(), "real_estate_projects", p.getId(), "CREATE", null, req);
        return mapper.toResponse(p);
    }

    @Transactional(readOnly = true)
    public List<ProjectDto.Response> listProjects() {
        return projectRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto.Response getProject(Long id) {
        return mapper.toResponse(findProject(id));
    }

    private RealEstateProject findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project " + id + " not found"));
    }

    // ---- Phases ----
    public PhaseDto.Response createPhase(PhaseDto.Request req) {
        RealEstateProject project = findProject(req.projectId());
        Phase phase = new Phase();
        phase.setStatus("ACTIVE");
        phase.setProject(project);
        phase.setName(req.name());
        phase.setCreatedBy(SecurityUtils.currentUserId());
        phase.setUpdatedBy(SecurityUtils.currentUserId());
        phase = phaseRepository.save(phase);
        auditService.log(SecurityUtils.currentUserId(), "phases", phase.getId(), "CREATE", null, req);
        return mapper.toResponse(phase);
    }

    @Transactional(readOnly = true)
    public List<PhaseDto.Response> listPhases(Long projectId) {
        return phaseRepository.findByProjectId(projectId).stream().map(mapper::toResponse).toList();
    }

    private Phase findPhase(Long id) {
        return phaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Phase " + id + " not found"));
    }

    // ---- Buildings ----
    public BuildingDto.Response createBuilding(BuildingDto.Request req) {
        Phase phase = findPhase(req.phaseId());
        Building building = new Building();
        building.setStatus("ACTIVE");
        building.setPhase(phase);
        building.setName(req.name());
        building.setCreatedBy(SecurityUtils.currentUserId());
        building.setUpdatedBy(SecurityUtils.currentUserId());
        building = buildingRepository.save(building);
        auditService.log(SecurityUtils.currentUserId(), "buildings", building.getId(), "CREATE", null, req);
        return mapper.toResponse(building);
    }

    @Transactional(readOnly = true)
    public List<BuildingDto.Response> listBuildings(Long phaseId) {
        return buildingRepository.findByPhaseId(phaseId).stream().map(mapper::toResponse).toList();
    }

    private Building findBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Building " + id + " not found"));
    }

    // ---- Units ----
    public UnitDto.Response createUnit(UnitDto.Request req) {
        Building building = findBuilding(req.buildingId());
        Unit unit = new Unit();
        unit.setStatus(UnitStatus.AVAILABLE);
        unit.setBuilding(building);
        unit.setUnitNumber(req.unitNumber());
        unit.setUnitType(req.unitType());
        unit.setArea(req.area());
        unit.setFloor(req.floor());
        unit.setPrice(req.price());
        unit.setCreatedBy(SecurityUtils.currentUserId());
        unit.setUpdatedBy(SecurityUtils.currentUserId());
        unit = unitRepository.save(unit);
        auditService.log(SecurityUtils.currentUserId(), "units", unit.getId(), "CREATE", null, req);
        return mapper.toResponse(unit);
    }

    @Transactional(readOnly = true)
    public List<UnitDto.Response> listUnits(Long buildingId) {
        return unitRepository.findByBuildingId(buildingId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UnitDto.Response getUnit(Long id) {
        return mapper.toResponse(findUnit(id));
    }

    /** Dynamic filter search - see UnitSpecifications for the composable predicates. */
    @Transactional(readOnly = true)
    public List<UnitDto.Response> searchUnits(String status, Long buildingId, BigDecimal minPrice, BigDecimal maxPrice) {
        Specification<Unit> spec = Specification
                .where(UnitSpecifications.hasStatus(status))
                .and(UnitSpecifications.inBuilding(buildingId))
                .and(UnitSpecifications.priceAtLeast(minPrice))
                .and(UnitSpecifications.priceAtMost(maxPrice));
        return unitRepository.findAll(spec).stream().map(mapper::toResponse).toList();
    }

    Unit findUnit(Long id) {
        return unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unit " + id + " not found"));
    }
}
