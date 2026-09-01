package com.realestate.platform.controller;

import com.realestate.platform.dto.UserDto;
import com.realestate.platform.service.UserAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** No business logic here - everything delegates to UserAdminService. */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('USER_MANAGE')")
public class UserAdminController {

    private final UserAdminService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto.Response createUser(@Valid @RequestBody UserDto.Request req) {
        return service.createUser(req);
    }

    @GetMapping
    public List<UserDto.Response> listUsers() {
        return service.listUsers();
    }
}
