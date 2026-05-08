package com.misforio.controller;
import com.misforio.dto.task.*;
import com.misforio.mapper.TMapper;
import com.misforio.model.*;
import com.misforio.repository.URepository;
import com.misforio.service.PService;
import com.misforio.service.TService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TController
{
    private final TService tService;
    private final URepository uRepository;
    private final PService pService;
    //Tworzenie taska
    @PostMapping("/project/{projectId}")
    public ResponseEntity<Task> create(@PathVariable Long projectId, @RequestBody TCreateDTO dto, Authentication auth)
    {
        if (!pService.isUserInProject(auth.getName(), projectId)) {
            throw new RuntimeException("Brak dostępu");
        }
        Task saved = tService.create(projectId, dto,auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @PatchMapping("/{id}/edit")
    public ResponseEntity<Task> update(@PathVariable Long id,  @RequestBody TUpdateDTO dto)
    {
        return ResponseEntity.ok(tService.updateTask(id, dto));
    }
    @GetMapping
    public Page<TResponceDTO> getAll(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size)
    {
        return tService.findAll(PageRequest.of(page, size)).map(TMapper::toDto);
    }
    @GetMapping("/project/{projectId}")
    public List<TResponceDTO> getProject(@PathVariable Long projectId, Authentication auth)
    {
        String username = auth.getName();
        if(!pService.isUserInProject(username,projectId))
        {
            throw new RuntimeException("Brak dostępu");
        }
        return tService.findProject(projectId)
                .stream()
                .map(TMapper::toDto)
                .toList();
    }

    @GetMapping("/user/{userId}")
    public List<Task> getUser(@PathVariable Long userId)
    {
        return tService.findUsers(userId);
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Void> delete(@PathVariable Long id)
    {
        tService.delete(id);
        return ResponseEntity.noContent().build();
    }
    // Przypisanie użytkownika do zadania
    @PatchMapping("/{taskId}/assign/{userId}")
    public ResponseEntity<Task> assign(@PathVariable Long taskId, @PathVariable Long userId)
    {
        Task assignedtask = tService.assigned(taskId, userId);
        return ResponseEntity.ok(assignedtask);
    }
    @PutMapping("/{id}/status")
    public Task updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body ,Authentication auth)
    {
        String status = body.get("status");
        String note = body.get("note");
        String fileUrl = body.get("fileUrl");
        return tService.update(id, TaskStatus.valueOf(status), note, fileUrl, auth.getName());
    }
    @PostMapping("/{taskId}/request/{userId}")
    public ResponseEntity<Void> requestTask(@PathVariable Long taskId,@PathVariable Long userId) {
        tService.requestTask(userId, taskId);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/request/{requestId}/accept")
    public ResponseEntity<Void> accept(@PathVariable Long requestId,Authentication auth)
    {
        tService.acceptRequest(requestId, auth.getName());
        return ResponseEntity.ok().build();
    }
    @PostMapping("/request/{requestId}/reject")
    public ResponseEntity<Void> reject(@PathVariable Long requestId,Authentication auth)
    {
        tService.rejectRequest(requestId, auth.getName());
        return ResponseEntity.ok().build();
    }
    @GetMapping("/request/projects/{projectId}")
    public List<RequestDTO> getRequests(@PathVariable Long projectId)
    {
        return tService.getRequestsByProject(projectId);
    }
    //wzięcie taska
    @PostMapping("/{taskId}/take")
    public void takeTask(@PathVariable Long taskId, Principal principal)
    {
        tService.takeTask(taskId,principal.getName());
    }
    @PostMapping("/{taskId}/submit")
    public ResponseEntity<?> submitTask(@PathVariable Long taskId, @RequestBody TSubmitDTO dto, Principal principal)
    {
        tService.update(taskId,TaskStatus.ACCEPTANCE,dto.note(), dto.fileUrl(), principal.getName());
        return ResponseEntity.ok().build();
    }

}