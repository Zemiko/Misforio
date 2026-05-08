package com.misforio.mapper;
import com.misforio.dto.task.TCreateDTO;
import com.misforio.dto.task.TResponceDTO;
import com.misforio.model.Task;
import com.misforio.model.User;

import java.util.List;


public class TMapper
{
    public static Task toEntity(TCreateDTO dto)
    {
        Task ntask = new Task();
        ntask.setTitle(dto.title());
        ntask.setDescription(dto.description());
        return ntask;
    }
    public static TResponceDTO toDto(Task task)
    {
        return new TResponceDTO(
                task.getId(),
                task.getTitle(),
                task.getStatus().name(),
                task.getProject().getId(),
                task.getDescription(),
                task.getAssignedUsers()
                        .stream()
                        .map(User::getEmail)
                        .toList(),
                task.getManager() != null ? task.getManager().getEmail() : null,
                task.getMaxSlots(),
                task.getAssignedUsers().size(),
                task.getNote(),
                task.getUrl(),
                task.getCreatedAt(),
                task.getDeadline()
        );
    }
}
