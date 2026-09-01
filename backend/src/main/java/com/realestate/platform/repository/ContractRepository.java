package com.realestate.platform.repository;

import com.realestate.platform.entity.Contract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    boolean existsByReservationId(Long reservationId);
    Optional<Contract> findByReservationId(Long reservationId);
    boolean existsByContractNumber(String contractNumber);
}
