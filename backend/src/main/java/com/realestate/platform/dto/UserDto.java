package com.realestate.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public class UserDto {

    public record Request(
            @NotBlank String username,
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotBlank String fullName,
            String phone,
            @NotEmpty Set<String> roleNames
    ) {
    }

    public record Response(
            Long id,
            String username,
            String email,
            String fullName,
            String phone,
            boolean enabled,
            Set<String> roleNames
    ) {
    }
}
