package com.realestate.platform.controller;

import com.realestate.platform.dto.PaymentDto;
import com.realestate.platform.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** No business logic here - everything delegates to PaymentService. */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    @PreAuthorize("hasAuthority('PAYMENT_RECORD')")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto.Response record(@Valid @RequestBody PaymentDto.Request req) {
        return service.recordPayment(req);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PAYMENT_VIEW')")
    public List<PaymentDto.Response> listByInstallment(@RequestParam Long installmentId) {
        return service.listByInstallment(installmentId);
    }
}
