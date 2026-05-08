package com.misforio.mapper;

import com.misforio.dto.user.UCreateDTO;
import com.misforio.dto.user.UResponseDTO;
import com.misforio.model.Role;
import com.misforio.model.User;

public class UMapper
{
    public static User toEntity(UCreateDTO dto)
    {
        User nuser = new User();
        nuser.setUsername(dto.username());
        nuser.setEmail(dto.email());
        nuser.setPassword(dto.password());
        return nuser;
    }
    public static UResponseDTO toDTO(User user, Role projectRole)
    {
        Long now = System.currentTimeMillis();
        Long sessionTime = user.getLastLogin() !=null
                ? now - user.getLastLogin():0;
        boolean isOnline = user.getLastActivity() !=null &&
            (now - user.getLastActivity()<60000);
        return new UResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getAvatarUrl(),
                user.getRole() != null ? user.getRole().name() : "WORKER",
                projectRole != null ? projectRole.name() : "WORKER",
                user.getLastLogin(),
                user.getLastActivity(),
                isOnline,
                sessionTime
                );
    }
    public static UResponseDTO toDTO(User user)
    {
        return toDTO(user, user.getRole());
    }
}
