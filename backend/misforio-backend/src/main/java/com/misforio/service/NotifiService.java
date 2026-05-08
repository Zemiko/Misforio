package com.misforio.service;

import com.misforio.model.Notification;
import com.misforio.model.NotificationType;
import com.misforio.model.User;
import com.misforio.repository.NotifiRepository;
import com.misforio.repository.URepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotifiService
{
    private final NotifiRepository notifiRepository;
    private final URepository uRepository;

    public void create(String email, String message, NotificationType type, Long relatedId, String relatedType)
    {
        User user = uRepository.findByEmailAndDeletedFalse(email).orElseThrow();
        Notification notifi = new Notification();
        notifi.setUser(user);
        notifi.setMessage(message);
        notifi.setType(type);
        notifi.setRelatedId(relatedId);
        notifi.setRelatedType(relatedType);
        notifiRepository.save(notifi);
    }
    public List<Notification> getMy(String email)
    {
        return notifiRepository.findByUser_EmailOrderByCreatedAtDesc(email);
    }
    public void markAsRead(Long id)
    {
        Notification notifi = notifiRepository.findById(id).orElseThrow();
        notifi.setRead(true);
        notifiRepository.save(notifi);
    }
}
