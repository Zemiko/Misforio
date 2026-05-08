package com.misforio.service;

import com.misforio.dto.project.PCreateDTO;
import com.misforio.exception.NotFoundException;
import com.misforio.model.*;
import com.misforio.repository.PRepository;
import com.misforio.repository.UPRepository;
import com.misforio.repository.URepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PService
{
    private final PRepository pRepository;
    private final URepository uRepository;
    private final UPRepository upRepository;
    public Project create(PCreateDTO dto, String username)
    {
        User user = uRepository.findByEmailAndDeletedFalse(username)
                .orElseThrow(() -> new RuntimeException("USER NOT FOUND: " + username));
        Project nproject = Project.builder()
                .title(dto.title())
                .description(dto.description())
                .inviteCode(generateInviteCode())
                .deleted(false).build();
        Project saved = pRepository.save(nproject);
        uToProject(saved.getId(), user.getId(), Role.OWNER);
        return saved;
    }
    public Project findById(Long id)
    {
        return pRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new NotFoundException("Project not found"));
    }
    public Page<Project> findAll(Pageable pageable)
    {
        return pRepository.findByDeletedFalse(pageable);
    }
    public void delete(Long id)
    {
        Project dproject = findById(id);
        dproject.setDeleted(true);
        pRepository.save(dproject);
    }
    public List<Project> getProjectsByUser(String username)
    {
        User user = uRepository.findByEmailAndDeletedFalse(username).orElseThrow();

        return upRepository.findByUser_Id(user.getId())
                .stream()
                .map(UserProject::getProject)
                .filter(p->!p.isDeleted())
                .toList();
    }
    //Dodanie użytkownika do projektu
    public void uToProject(Long projectId, Long userId, Role role)
    {
        if(upRepository.existsByUser_IdAndProject_Id(userId, projectId))
        {
            return;
        }
        Project chosenProject = pRepository.findByIdAndDeletedFalse(projectId).orElseThrow(() -> new NotFoundException("Project not found"));
        User chosenUser = uRepository.findByIdAndDeletedFalse(userId).orElseThrow(() -> new NotFoundException("User not found"));
        UserProject up = new UserProject();
        up.setUser(chosenUser);
        up.setProject(chosenProject);
        up.setRole(role);
        UserProjectId id = new UserProjectId(userId, projectId);
        up.setId(id);
        try {
            upRepository.save(up);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //Usuwanie użytkownika z projektu
    public Project removeFromProject(Long projectId, Long userId)
    {
        Project chosenProject = pRepository.findByIdAndDeletedFalse(projectId).orElseThrow(() -> new NotFoundException("Project not found"));
        User chosenUser = uRepository.findByIdAndDeletedFalse(userId).orElseThrow(() -> new NotFoundException("User not found"));

        UserProject up = upRepository.findByUser_IdAndProject_Id(chosenUser.getId(), projectId)
                .orElseThrow(() -> new RuntimeException("User not in project"));

        upRepository.delete(up);
        return pRepository.save(chosenProject);
    }
    private String generateInviteCode()
    {
        return UUID.randomUUID().toString().substring(0, 8);
    }
    public boolean isUserInProject(String username, Long projectId)
    {
        User user = uRepository.findByEmailAndDeletedFalse(username).orElseThrow();
        return upRepository.existsByUser_IdAndProject_Id(user.getId(), projectId);
    }
    public void removeUser(Long userId,Long projectId ) {
        UserProject pu = upRepository.findByUser_IdAndProject_Id(userId, projectId)
                .orElseThrow();

        upRepository.delete(pu);
    }

    public void updateUserRole(Long userId, Long projectId , Role role) {
        UserProject pu = upRepository.findByUser_IdAndProject_Id(userId, projectId)
                .orElseThrow();

        pu.setRole(role);
        upRepository.save(pu);
    }
    //helper do roli
    public Role getUserRoleInProject(String username, Long projectId)
    {
        User user = uRepository.findByEmailAndDeletedFalse(username).orElseThrow();
        UserProject up = upRepository.findByUser_IdAndProject_Id(user.getId(),projectId).orElseThrow();
        return up.getRole();
    }
    // usuwanie projektu
    public void deleteProject(Long projectId, String username)
    {
        Project project = pRepository.findByIdAndDeletedFalse(projectId)
                .orElseThrow(()-> new RuntimeException(("Nie znaleziono projektu")));
        Role role = getUserRoleInProject(username, projectId);
        if(role != Role.OWNER)
        {
            throw new RuntimeException("Brak uprawnień");
        }
        project.setDeleted(true);
        pRepository.save(project);
    }
    // wyjście z projektu
    public void leaveProject(Long projectId, String username)
    {
        User user = uRepository.findByEmailAndDeletedFalse(username)
                .orElseThrow();
        UserProject up = upRepository.findByUser_IdAndProject_Id(user.getId(), projectId)
                .orElseThrow(()-> new RuntimeException("Nie jesteś w projekcie"));
        if(up.getRole() == Role.OWNER)
        {
            throw new RuntimeException("Owner nie może opuścić projektu");
        }
        upRepository.delete(up);
    }
}
