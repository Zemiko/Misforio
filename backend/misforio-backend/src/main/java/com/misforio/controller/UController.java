package com.misforio.controller;

import com.misforio.dto.user.ChPasswordDTO;
import com.misforio.dto.user.UCreateDTO;
import com.misforio.dto.user.UResponseDTO;
import com.misforio.dto.user.UUpdateDTO;
import com.misforio.mapper.UMapper;
import com.misforio.model.InvitationStatus;
import com.misforio.model.ProjectInvitation;
import com.misforio.model.Role;
import com.misforio.model.User;
import com.misforio.repository.InvRepository;
import com.misforio.repository.URepository;
import com.misforio.service.PService;
import com.misforio.service.UService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UController
{
    private final UService uService;
    private final URepository uRepository;
    private final PService pService;
    private final InvRepository invRepository;
    @PostMapping
    public ResponseEntity<UResponseDTO> create(@Valid @RequestBody UCreateDTO dto) {

        User user = UMapper.toEntity(dto);
        User saved = uService.create(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UMapper.toDTO(saved));
    }

    @GetMapping
    public Page<UResponseDTO> getAll(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size)
    {
        return uService.findAll(PageRequest.of(page, size)).map(UMapper::toDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id)
    {
        uService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me")
    public UResponseDTO updateMe(
            Authentication authentication,
            @RequestBody UUpdateDTO dto
    ){
        String email = authentication.getName();
        User user = uRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User updated = uService.updateProfile(user.getUsername(), dto);
        return UMapper.toDTO(updated);
    }
    @GetMapping("/me")
    public UResponseDTO getMe(Authentication authentication)
    {
        if(authentication == null || authentication.getPrincipal() == null)
        {
            throw new RuntimeException("User not authenticated");
        }
        User user = uRepository.findByEmailAndDeletedFalse(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return UMapper.toDTO(user, user.getRole());
    }
    @GetMapping("/project/{projectId}")
    public List<UResponseDTO> getUsersByProject(@PathVariable Long projectId)
    {
        return uService.getUsersByProject(projectId);
    }
    @PostMapping("/{projectId}/invite")
    public void inviteUser(@PathVariable Long projectId, @RequestParam String email, Authentication auth)
    {

        if(auth == null)
        {
            throw new RuntimeException("AUTH IS NULL");
        }
        String inviter = auth.getName();
        if(!pService.isUserInProject(inviter,projectId))
        {
            throw new RuntimeException("User nie jest w projekcie");
        }
        Role role = pService.getUserRoleInProject(inviter,projectId);
        if(role== Role.WORKER)
        {
            throw new RuntimeException("Brak uprawnień");
        }
        uService.createInvite(email,projectId);
    }
    @GetMapping("/my-invites")
    public List<ProjectInvitation> getMyInvites(Authentication auth)
    {
        return invRepository.findByEmailAndStatus(auth.getName(), InvitationStatus.PENDING);
    }
    @PostMapping("/accept/{id}")
    public void acceptInvite(@PathVariable Long id, Authentication auth)
    {
        ProjectInvitation inv = invRepository.findById(id).orElseThrow();

        if(!inv.getEmail().equals(auth.getName()))
            throw new RuntimeException("Zaproszenie nie dotyczy tego użytkownika");

        inv.setStatus(InvitationStatus.ACCEPTED);

        User user = uRepository.findByEmailAndDeletedFalse(auth.getName()).orElseThrow();

        pService.uToProject(inv.getProject().getId(), user.getId(), Role.WORKER);
    }
    @PostMapping("/reject/{id}")
    public void rejectInvite(@PathVariable Long id)
    {
        ProjectInvitation inv = invRepository.findById(id).orElseThrow();
        inv.setStatus(InvitationStatus.REJECTED);
    }
    @GetMapping("/whoami")
    public String whoami(Authentication auth) {
        return auth.getName();
    }
    @PostMapping("/activity")
    public void updateActivity(Authentication auth)
    {
        String email = auth.getName();
        User user = uRepository.findByEmailAndDeletedFalse(email).orElseThrow();

        user.setLastActivity(System.currentTimeMillis());
        uRepository.save(user);
    }
    @DeleteMapping("/{projectId}/users/{userId}")
    public ResponseEntity<Void> removeUser(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {
        pService.removeUser(userId,projectId);
        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{projectId}/users/{userId}/role")
    public ResponseEntity<Void> updateRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @RequestBody Map<String, String> body
    ) {
        pService.updateUserRole(
                userId,
                projectId,
                Role.valueOf(body.get("role"))
        );
        return ResponseEntity.ok().build();
    }
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            Authentication authentication,
            @RequestBody ChPasswordDTO dto
            )
    {
        uService.changePassword(
                authentication.getName(),
                dto
        );
        return ResponseEntity.ok("Hasło zmienione");
    }
}