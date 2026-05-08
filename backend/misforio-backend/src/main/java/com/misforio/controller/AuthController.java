package com.misforio.controller;

import com.misforio.dto.account.LoginDTO;
import com.misforio.dto.account.RegisterDTO;
import com.misforio.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public void register(@RequestBody RegisterDTO dto) {
        authService.register(dto);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam String token)
    {
        authService.verifyAccount(token);
        return ResponseEntity.ok("Konto aktywne");
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email)
    {
        authService.forgotPassword(email);
        return ResponseEntity.ok("Email wysłany");
    }
    @PostMapping("/reset-password")
    public  ResponseEntity<?> resetPassword(@RequestParam String token, @RequestParam String newPassword)
    {
        authService.resetPassword(token, newPassword);
        return ResponseEntity.ok("Hasło zmienione");
    }
}
