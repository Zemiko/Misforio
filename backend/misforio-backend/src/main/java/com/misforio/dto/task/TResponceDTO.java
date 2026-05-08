package com.misforio.dto.task;


import java.time.LocalDateTime;
import java.util.List;

public record TResponceDTO(
        Long id,
        String title,
        String status,
        Long projectId,
        String description,
        List<String> usernames,
        String managerEmail,
        Integer maxSlots,
        Integer assignedCount,
        String note,
        String url,
        LocalDateTime createdAt,
        LocalDateTime deadline
){}
