package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Reservation;
import com.realestate.platform.entity.ReservationStatus;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.exception.UnitNotAvailableException;
import com.realestate.platform.mapper.SalesMapper;
import com.realestate.platform.notification.NotificationEvent;
import com.realestate.platform.notification.NotificationService;
import com.realestate.platform.repository.BrokerRepository;
import com.realestate.platform.repository.CustomerRepository;
import com.realestate.platform.repository.ReservationRepository;
import com.realestate.platform.repository.UnitRepository;
import com.realestate.platform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Centerpiece #1: concurrency-safe unit reservation.
 *
 * reserveUnit() never trusts an in-memory "is this unit available" read.
 * It always goes through UnitRepository#tryReserve, a single guarded
 * UPDATE ... WHERE status = 'AVAILABLE' statement. Exactly one of any
 * number of truly concurrent callers targeting the same unit id can have
 * that statement affect a row; every other caller gets 0 rows affected and
 * a typed UnitNotAvailableException (mapped to HTTP 409 by
 * GlobalExceptionHandler). See UnitRepository#tryReserve for why this is
 * safe under real concurrent load (Postgres row-lock + WHERE re-evaluation
 * semantics), not just "usually works."
 */
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UnitRepository unitRepository;
    private final CustomerRepository customerRepository;
    private final BrokerRepository brokerRepository;
    private final SalesMapper mapper;
    private final AuditService auditService;
    private final NotificationService notificationService;

    /**
     * REQUIRES_NEW: each reservation attempt is its own standalone
     * transaction/connection, exactly mirroring two independent concurrent
     * HTTP requests hitting this method - which is what the concurrency
     * test exercises directly at the service layer.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ReservationDto.Response reserveUnit(ReservationDto.Request req) {
        if (!customerRepository.existsById(req.customerId())) {
            throw new ResourceNotFoundException("Customer " + req.customerId() + " not found");
        }
        if (!unitRepository.existsById(req.unitId())) {
            throw new ResourceNotFoundException("Unit " + req.unitId() + " not found");
        }
        if (req.brokerId() != null && !brokerRepository.existsById(req.brokerId())) {
            throw new ResourceNotFoundException("Broker " + req.brokerId() + " not found");
        }

        Long actorId = SecurityUtils.currentUserId();
        // tryReserve clears the persistence context (clearAutomatically = true) so the
        // lazy references obtained below always resolve against fresh, post-update state.
        int rowsAffected = unitRepository.tryReserve(req.unitId(), actorId);
        if (rowsAffected == 0) {
            throw new UnitNotAvailableException(req.unitId());
        }

        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCustomer(customerRepository.getReferenceById(req.customerId()));
        reservation.setUnit(unitRepository.getReferenceById(req.unitId()));
        reservation.setBroker(req.brokerId() != null ? brokerRepository.getReferenceById(req.brokerId()) : null);
        reservation.setReservationDate(OffsetDateTime.now());
        reservation.setReservationAmount(req.reservationAmount());
        reservation.setCreatedBy(actorId);
        reservation.setUpdatedBy(actorId);
        reservation = reservationRepository.save(reservation);

        auditService.log(actorId, "units", req.unitId(), "RESERVE", null, "RESERVED");
        auditService.log(actorId, "reservations", reservation.getId(), "CREATE", null, req);
        notificationService.notify(NotificationEvent.reservationConfirmed(req.customerId(), req.unitId()));

        return mapper.toResponse(reservation);
    }

    @Transactional
    public ReservationDto.Response cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation " + reservationId + " not found"));
        Long actorId = SecurityUtils.currentUserId();
        int released = unitRepository.tryRelease(reservation.getUnit().getId(), actorId);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setUpdatedBy(actorId);
        reservation = reservationRepository.save(reservation);
        auditService.log(actorId, "reservations", reservation.getId(), "CANCEL", null, "CANCELLED");
        if (released == 1) {
            auditService.log(actorId, "units", reservation.getUnit().getId(), "RELEASE", "RESERVED", "AVAILABLE");
        }
        return mapper.toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationDto.Response> listByUnit(Long unitId) {
        return reservationRepository.findByUnitId(unitId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservationDto.Response getReservation(Long id) {
        return mapper.toResponse(reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation " + id + " not found")));
    }
}
