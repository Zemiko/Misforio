package com.misforio.dto.task;

import com.misforio.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TSUpdateDTO(@NotNull TaskStatus status) {
}
