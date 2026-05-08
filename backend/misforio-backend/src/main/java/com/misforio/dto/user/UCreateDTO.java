package com.misforio.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UCreateDTO(@NotBlank String username, @Email String email,@NotBlank String password){}
