package com.realestate.platform.mapper;

import com.realestate.platform.dto.BuildingDto;
import com.realestate.platform.dto.PhaseDto;
import com.realestate.platform.dto.ProjectDto;
import com.realestate.platform.dto.UnitDto;
import com.realestate.platform.entity.Building;
import com.realestate.platform.entity.Phase;
import com.realestate.platform.entity.RealEstateProject;
import com.realestate.platform.entity.Unit;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectDto.Response toResponse(RealEstateProject p) {
        return new ProjectDto.Response(p.getId(), p.getName(), p.getDescription(), p.getLocation(), p.getStatus());
    }

    public PhaseDto.Response toResponse(Phase p) {
        return new PhaseDto.Response(p.getId(), p.getProject().getId(), p.getName(), p.getStatus());
    }

    public BuildingDto.Response toResponse(Building b) {
        return new BuildingDto.Response(b.getId(), b.getPhase().getId(), b.getName(), b.getStatus());
    }

    public UnitDto.Response toResponse(Unit u) {
        return new UnitDto.Response(u.getId(), u.getBuilding().getId(), u.getUnitNumber(), u.getUnitType(),
                u.getArea(), u.getFloor(), u.getPrice(), u.getStatus());
    }
}
