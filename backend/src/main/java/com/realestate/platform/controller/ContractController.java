package com.realestate.platform.controller;

import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.service.ContractService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** No business logic here - everything delegates to ContractService. */
@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService service;

    @PostMapping
    @PreAuthorize("hasAuthority('CONTRACT_MANAGE')")
    @ResponseStatus(HttpStatus.CREATED)
    public ContractDto.Response signContract(@Valid @RequestBody ContractDto.Request req) {
        return service.signContract(req);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CONTRACT_VIEW')")
    public ContractDto.Response get(@PathVariable Long id) {
        return service.getContract(id);
    }
}
