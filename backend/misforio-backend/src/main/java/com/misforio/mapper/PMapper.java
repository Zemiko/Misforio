package com.misforio.mapper;

import com.misforio.dto.project.PCreateDTO;
import com.misforio.dto.project.PResponceDTO;
import com.misforio.model.Project;

public class PMapper
{
    public static Project toEntity(PCreateDTO dto)
    {
        Project nproject = new Project();
        nproject.setTitle(dto.title());
        nproject.setDescription(dto.description());
        return nproject;
    }
    public static PResponceDTO toDTO(Project project)
    {
        return new PResponceDTO(project.getId(), project.getTitle(), project.getDescription(), project.getInviteCode());
    }
}
