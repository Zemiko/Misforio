package com.misforio.controller;

import com.misforio.model.Notification;
import com.misforio.service.NotifiService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotifiController
{
    private final NotifiService notifiService;
    @GetMapping
    public List<Notification> getMy(Authentication auth)
    {
        return notifiService.getMy(auth.getName());
    }
    @PostMapping("/read/{id}")
    public void markRead(@PathVariable Long id)
    {
        notifiService.markAsRead(id);
    }
}
