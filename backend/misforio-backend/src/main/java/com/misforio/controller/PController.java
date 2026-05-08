package com.misforio.controller;
import com.misforio.dto.project.PCreateDTO;
import com.misforio.dto.project.PResponceDTO;
import com.misforio.mapper.PMapper;
import com.misforio.model.Project;
import com.misforio.model.Role;
import com.misforio.model.User;
import com.misforio.repository.PRepository;
import com.misforio.repository.URepository;
import com.misforio.service.PService;
import com.misforio.service.UService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class PController
{
    private final PService pService;
    private final PRepository pRepository;
    private final URepository uRepository;
    private final UService uService;
    @PostMapping
    public ResponseEntity<Project> create(@RequestBody PCreateDTO dto, Authentication auth)
    {
        Project saved = pService.create(dto, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @GetMapping("/id/{id}")
    public Project getById(@PathVariable Long id, Authentication auth)
    {
        String username = auth.getName();

        if(!pService.isUserInProject(username,id))
        {
            throw new RuntimeException("Brak dostępu");
        }
        return pService.findById(id);
    }

    @GetMapping
    public ResponseEntity<Page<PResponceDTO>> getAll(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size)
    {
        return ResponseEntity.ok(pService.findAll(PageRequest.of(page, size)).map(PMapper::toDTO));
    }
    @GetMapping("my")
    public List<Project> getUserByProjects( Authentication auth)
    {
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            throw new RuntimeException("Not authenticated");
        }

        return pService.getProjectsByUser(auth.getName());
    }
    // Dodanie użytkownika do projektu
    @ PostMapping("{projectId}/users/{userId}")
    public ResponseEntity<Void> addUser(@PathVariable Long projectId, @PathVariable Long userId,@RequestParam Role role, Authentication auth)
    {
        if (!pService.isUserInProject(auth.getName(), projectId)) {
            throw new RuntimeException("Brak dostępu");
        }
        pService.uToProject(projectId, userId, role);
        return ResponseEntity.ok().build();
    }
    // Usuwanie użytkownika z projektu
    @DeleteMapping("/{projectId}/users/{userId}")
    public ResponseEntity<Void> removeUser(@PathVariable Long projectId, @PathVariable Long userId, Authentication auth)
    {
        if (!pService.isUserInProject(auth.getName(), projectId)) {
            throw new RuntimeException("Brak dostępu");
        }
        pService.removeFromProject(projectId, userId);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/join")
    public ResponseEntity<Project> join(@RequestParam String code, Authentication auth)
    {
        String username = auth.getName();
        Project project = pRepository.findByInviteCodeAndDeletedFalse(code)
                .orElseThrow(()->new RuntimeException("Invalid code"));
        User user = uRepository.findByEmailAndDeletedFalse(username).orElseThrow();
        pService.uToProject(project.getId(), user.getId(), Role.WORKER);
        return ResponseEntity.ok(project);
    }
    //usuwanie projektu
    @DeleteMapping("/{projectId}")
    public void deleteProject(@PathVariable Long projectId, Principal principal)
    {
        pService.deleteProject(projectId, principal.getName());
    }
    @DeleteMapping("/{projectId}/leave")
    public void leaveProject(@PathVariable Long projectId, Principal principal)
    {
        pService.leaveProject(projectId, principal.getName());
    }
}
