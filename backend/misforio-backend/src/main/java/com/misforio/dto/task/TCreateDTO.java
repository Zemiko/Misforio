package com.misforio.dto.task;

import com.misforio.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record TCreateDTO(
      String title,
      String description,
      List<Long> userIds,
      int maxSlots,
      LocalDateTime deadline,
      Long managerId
)
{}
