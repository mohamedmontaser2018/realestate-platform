package com.realestate.platform.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerDto {

    public record Request(
            @NotBlank String customerNumber,
            @NotBlank String name,
            String email,
            String phone
    ) {
    }

    public record Response(
            Long id,
            String customerNumber,
            String name,
            String email,
            String phone,
            String status
    ) {
    }
}
