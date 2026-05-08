package com.misforio.service;
import com.misforio.dto.user.ChPasswordDTO;
import com.misforio.dto.user.UResponseDTO;
import com.misforio.dto.user.UUpdateDTO;
import com.misforio.exception.NotFoundException;
import com.misforio.mapper.UMapper;
import com.misforio.model.*;
import com.misforio.repository.InvRepository;
import com.misforio.repository.PRepository;
import com.misforio.repository.UPRepository;
import com.misforio.repository.URepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UService
{
    private final  UPRepository upRepository;
    private final URepository uRepository;
    private final PRepository pRepository;
    private final PasswordEncoder passwordEncoder;
    private final InvRepository invRepository;
    private final NotifiService notifiService;
    public User create(User user)
    {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return uRepository.save(user);
    }

    public  User findById(Long id)
    {
        return uRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new NotFoundException("User not found"));
    }
    public Page<User> findAll(Pageable pageable)
    {
        return uRepository.findByDeletedFalse(pageable);
    }
    public void delete(Long id)
    {
        User duser  = findById(id);
        duser.setDeleted(true);
        uRepository.save(duser);
    }
    public User updateProfile(String username, UUpdateDTO dto)
    {
        User updateuser = uRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
        updateuser.setFirstName(dto.firstName());
        updateuser.setLastName(dto.lastName());
        updateuser.setAvatarUrl(dto.avatarUrl());
        return uRepository.save(updateuser);
    }
    public User findByUsername(String username)
    {
         return uRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new NotFoundException("User not found"));

    }
    public List<UResponseDTO> getUsersByProject(Long projectId)
    {
        return upRepository.findByProject_Id(projectId)
                .stream().map(up-> UMapper.toDTO(up.getUser(),up.getRole())).toList();
    }
    public List<ProjectInvitation> getMyInvites(String email)
    {
        return invRepository.findByEmailAndStatus(email,InvitationStatus.PENDING);
    }
    public void createInvite(String email, Long projectId)
    {
        Project project = pRepository.findByIdAndDeletedFalse(projectId).orElseThrow();
        ProjectInvitation inv = new ProjectInvitation();
        inv.setEmail(email);
        inv.setProject(project);
        inv.setStatus(InvitationStatus.PENDING);
        invRepository.save(inv);

        notifiService.create(
                email,
                "Zaproszenie do projektu: " + project.getTitle(),
                NotificationType.INVITE,
                projectId,
                "PROJECT"
        );
    }
    public void changePassword(String email, ChPasswordDTO dto)
    {
        User user = uRepository.findByEmailAndDeletedFalse(email).orElseThrow();
        if(!passwordEncoder.matches(dto.currentPassword(), user.getPassword()))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nieprawidłowe obecne hasło");
        }
        if(!dto.newPassword().equals(dto.confirmPassword()))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Hasła nie są zgodne");
        }
        if(passwordEncoder.matches(dto.newPassword(), user.getPassword()))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nowe hasło musi być inne niż obecne");
        }
        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        uRepository.save(user);
    }
}
