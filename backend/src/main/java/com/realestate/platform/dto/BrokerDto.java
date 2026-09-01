package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;

public class BrokerDto {

    public record Request(
            @NotBlank String name,
            String email,
            String phone,
            String licenseNumber
    ) {
    }

    public record Response(
            Long id,
            String name,
            String email,
            String phone,
            String licenseNumber,
            String status
    ) {
    }
}
