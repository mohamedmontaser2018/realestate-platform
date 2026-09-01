package com.realestate.platform.controller;

import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** No business logic here - everything delegates to ReservationService. */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService service;

    @PostMapping
    @PreAuthorize("hasAuthority('RESERVATION_CREATE')")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto.Response reserve(@Valid @RequestBody ReservationDto.Request req) {
        return service.reserveUnit(req);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('RESERVATION_MANAGE')")
    public ReservationDto.Response cancel(@PathVariable Long id) {
        return service.cancelReservation(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('RESERVATION_VIEW')")
    public ReservationDto.Response get(@PathVariable Long id) {
        return service.getReservation(id);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('RESERVATION_VIEW')")
    public List<ReservationDto.Response> listByUnit(@RequestParam Long unitId) {
        return service.listByUnit(unitId);
    }
}
