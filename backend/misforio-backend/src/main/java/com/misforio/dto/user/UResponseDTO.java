package com.misforio.dto.user;

import com.misforio.model.Role;

public record UResponseDTO(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String avatarUrl,
        String role,
        String projectRole,
        Long lastLogin,
        Long lastActivity,
        Boolean online,
        Long sessionTime
) {}
