package com.misforio.service;

import com.misforio.dto.account.LoginDTO;
import com.misforio.dto.account.RegisterDTO;
import com.misforio.model.Role;
import com.misforio.model.User;
import com.misforio.repository.URepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService
{
    private final URepository uRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;
    public void register(RegisterDTO dto) {
        if (!dto.email().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            throw new RuntimeException("Niepoprawny email");
        }
        if (uRepository.findByEmailAndDeletedFalse(dto.email()).isPresent()) {
            throw new RuntimeException("Email już istnieje");
        }
        if (!dto.password().matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#!$%&^?]).{8,}$")) {
            throw new RuntimeException("Hasło musi mieć min 8 znaków, dużą literę, cyfrę i znak specjalny ");
        }
        if (!dto.password().equals(dto.confirmPassword())) {
            throw new RuntimeException("Hasła się nie zgadzają");
        }

        User newUser = User.builder()
                .username(dto.username())
                .email(dto.email())
                .password(passwordEncoder.encode(dto.password()))
                .role(Role.WORKER)
                .enabled(false)
                .token(UUID.randomUUID().toString())
                .tokenExpiry(LocalDateTime.now().plusMinutes(30))
                .build();

        uRepository.save(newUser);
        sendVerificationMail(newUser);
    }

    public String login(LoginDTO dto)
    {
        User userToLogin =uRepository.findByEmailAndDeletedFalse(dto.email())
                .orElseThrow(()-> new RuntimeException("Nie znaleziono użytkownika"));
        if(!passwordEncoder.matches(dto.password(), userToLogin.getPassword()))
        {
            throw new RuntimeException("Złe hasło");
        }
        if(!userToLogin.isEnabled())
        {
            throw new RuntimeException("Konto nieaktywne (potwierdź email)");
        }

        userToLogin.setLastLogin(System.currentTimeMillis());
        userToLogin.setLastActivity(System.currentTimeMillis());
        userToLogin.setOnline(true);
        return jwtService.generateToken(userToLogin);
    }
    public void verifyAccount(String token)
    {
        User user = uRepository.findByToken(token)
                .orElseThrow(()-> new RuntimeException("Nieprawidłowy token"));
        if(user.getTokenExpiry().isBefore(LocalDateTime.now()))
        {
            throw new RuntimeException("Token wygasł");
        }
        user.setEnabled(true);
        user.setToken(null);
        user.setTokenExpiry(null);
        uRepository.save(user);
    }
    private void sendVerificationMail(User user)
    {
        String link = "http://localhost:5173/verify?token="+user.getToken();
        SimpleMailMessage mail=new SimpleMailMessage();
        mail.setTo(user.getEmail());
        mail.setSubject("Aktywacja konta");
        mail.setText("Kliknij liink aby aktywować konto:\n"+link);
        mailSender.send(mail);
    }
    public void forgotPassword(String email)
    {
        User user = uRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(()->new RuntimeException("Nie znaleziono użytkownika"));
        user.setResetPassToken(UUID.randomUUID().toString());
        user.setResetPassTokenExpiry(LocalDateTime.now().plusMinutes(30));
        uRepository.save(user);
        sendResetMail(user);
    }
    private void sendResetMail(User user)
    {
        String link ="http://localhost:5173/reset-password?token=" + user.getResetPassToken();
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(user.getEmail());
        mail.setSubject("Reset hasła");
        mail.setText("Kliknij aby zresetować hasło\n"+link);
        mailSender.send(mail);
    }
    public void resetPassword(String token, String newPassword)
    {
        User user = uRepository.findByResetPassToken(token)
                .orElseThrow(()-> new RuntimeException("Nieprawidłowy token"));
        if(user.getResetPassTokenExpiry().isBefore(LocalDateTime.now()))
        {
            throw new RuntimeException("Token wygasł");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetPassToken(null);
        user.setResetPassTokenExpiry(null);
        uRepository.save(user);
        {

        }
    }
}
