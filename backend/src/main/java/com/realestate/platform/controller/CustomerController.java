package com.realestate.platform.controller;

import com.realestate.platform.dto.BrokerDto;
import com.realestate.platform.dto.CustomerDto;
import com.realestate.platform.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService service;

    @PostMapping("/customers")
    @PreAuthorize("hasAuthority('CUSTOMER_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDto.Response createCustomer(@Valid @RequestBody CustomerDto.Request req) {
        return service.createCustomer(req);
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
    public List<CustomerDto.Response> listCustomers() {
        return service.listCustomers();
    }

    @GetMapping("/customers/{id}")
    @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
    public CustomerDto.Response getCustomer(@PathVariable Long id) {
        return service.getCustomer(id);
    }

    @PostMapping("/brokers")
    @PreAuthorize("hasAuthority('CUSTOMER_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public BrokerDto.Response createBroker(@Valid @RequestBody BrokerDto.Request req) {
        return service.createBroker(req);
    }

    @GetMapping("/brokers")
    @PreAuthorize("hasAuthority('CUSTOMER_VIEW')")
    public List<BrokerDto.Response> listBrokers() {
        return service.listBrokers();
    }
}
