package com.coachingplatform.backend.controller;

import com.coachingplatform.backend.dto.request.LoginRequest;
import com.coachingplatform.backend.dto.response.AuthResponse;
import com.coachingplatform.backend.entity.AppUser;
import com.coachingplatform.backend.exception.ResourceNotFoundException;
import com.coachingplatform.backend.repository.AppUserRepository;
import com.coachingplatform.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            Authentication auth,
            @RequestBody Map<String, String> req) {

        String userId      = (String) auth.getPrincipal();
        String oldPassword = req.get("oldPassword");
        String newPassword = req.get("newPassword");

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash()))
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Current password is incorrect"));

        if (newPassword.length() < 6)
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Min 6 characters required"));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Password changed!"));
    }
}