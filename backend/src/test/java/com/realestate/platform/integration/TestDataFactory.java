package com.realestate.platform.integration;

import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Building;
import com.realestate.platform.entity.Customer;
import com.realestate.platform.entity.Phase;
import com.realestate.platform.entity.RealEstateProject;
import com.realestate.platform.entity.Unit;
import com.realestate.platform.entity.UnitStatus;
import com.realestate.platform.repository.BuildingRepository;
import com.realestate.platform.repository.CustomerRepository;
import com.realestate.platform.repository.PhaseRepository;
import com.realestate.platform.repository.RealEstateProjectRepository;
import com.realestate.platform.repository.UnitRepository;
import com.realestate.platform.service.ContractService;
import com.realestate.platform.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/** Creates minimal valid fixtures directly via repositories for integration tests. */
@Component
public class TestDataFactory {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    @Autowired
    private RealEstateProjectRepository projectRepository;
    @Autowired
    private PhaseRepository phaseRepository;
    @Autowired
    private BuildingRepository buildingRepository;
    @Autowired
    private UnitRepository unitRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ContractService contractService;

    public Unit createAvailableUnit(BigDecimal price) {
        RealEstateProject project = new RealEstateProject();
        project.setStatus("ACTIVE");
        project.setName("Test Project");
        project = projectRepository.save(project);

        Phase phase = new Phase();
        phase.setStatus("ACTIVE");
        phase.setProject(project);
        phase.setName("Phase 1");
        phase = phaseRepository.save(phase);

        Building building = new Building();
        building.setStatus("ACTIVE");
        building.setPhase(phase);
        building.setName("Building A");
        building = buildingRepository.save(building);

        Unit unit = new Unit();
        unit.setStatus(UnitStatus.AVAILABLE);
        unit.setBuilding(building);
        unit.setUnitNumber("U-" + COUNTER.incrementAndGet());
        unit.setUnitType("APARTMENT");
        unit.setArea(new BigDecimal("120.00"));
        unit.setFloor(3);
        unit.setPrice(price);
        return unitRepository.save(unit);
    }

    public Customer createCustomer() {
        Customer customer = new Customer();
        customer.setStatus("ACTIVE");
        customer.setCustomerNumber("CUST-" + COUNTER.incrementAndGet());
        customer.setName("Test Customer " + COUNTER.get());
        customer.setEmail("customer" + COUNTER.get() + "@example.com");
        customer.setPhone("0100000000" + (COUNTER.get() % 10));
        return customerRepository.save(customer);
    }
}
