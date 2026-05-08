package com.misforio.dto.account;

public record RegisterDTO (
        String username,
        String email,
        String password,
        String confirmPassword
){}

