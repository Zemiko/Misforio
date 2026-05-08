package com.misforio.dto.user;

public record ChPasswordDTO(
        String currentPassword,
        String newPassword,
        String confirmPassword
) {}
