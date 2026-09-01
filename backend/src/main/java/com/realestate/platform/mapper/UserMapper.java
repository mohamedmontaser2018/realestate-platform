package com.realestate.platform.mapper;

import com.realestate.platform.dto.UserDto;
import com.realestate.platform.entity.Role;
import com.realestate.platform.entity.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserDto.Response toResponse(User u) {
        return new UserDto.Response(
                u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getPhone(), u.isEnabled(),
                u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
    }
}
