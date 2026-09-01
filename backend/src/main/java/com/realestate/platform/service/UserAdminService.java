package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.UserDto;
import com.realestate.platform.entity.Role;
import com.realestate.platform.entity.User;
import com.realestate.platform.exception.InvalidStateException;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.mapper.UserMapper;
import com.realestate.platform.repository.RoleRepository;
import com.realestate.platform.repository.UserRepository;
import com.realestate.platform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class UserAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;
    private final AuditService auditService;

    public UserDto.Response createUser(UserDto.Request req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new InvalidStateException("Username already in use: " + req.username());
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new InvalidStateException("Email already in use: " + req.email());
        }
        Set<Role> roles = new HashSet<>();
        for (String roleName : req.roleNames()) {
            roles.add(roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName)));
        }
        User user = new User();
        user.setStatus("ACTIVE");
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName());
        user.setPhone(req.phone());
        user.setEnabled(true);
        user.setRoles(roles);
        user.setCreatedBy(SecurityUtils.currentUserId());
        user.setUpdatedBy(SecurityUtils.currentUserId());
        user = userRepository.save(user);
        auditService.log(SecurityUtils.currentUserId(), "users", user.getId(), "CREATE", null,
                req.username() + " roles=" + req.roleNames());
        return mapper.toResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto.Response> listUsers() {
        return userRepository.findAll().stream().map(mapper::toResponse).toList();
    }
}
