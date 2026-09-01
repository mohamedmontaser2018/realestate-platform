package com.realestate.platform.repository;

import com.realestate.platform.entity.RealEstateProject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RealEstateProjectRepository extends JpaRepository<RealEstateProject, Long> {
}
