package com.misforio.dto.project;

import jakarta.validation.constraints.NotBlank;

public record PCreateDTO(@NotBlank String title,@NotBlank String description){}
