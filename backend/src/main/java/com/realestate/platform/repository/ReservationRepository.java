package com.realestate.platform.repository;

import com.realestate.platform.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUnitId(Long unitId);
    List<Reservation> findByCustomerId(Long customerId);
}
