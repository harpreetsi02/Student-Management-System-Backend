package com.coachingplatform.backend.service;

import com.coachingplatform.backend.dto.request.LoginRequest;
import com.coachingplatform.backend.dto.response.AuthResponse;
import com.coachingplatform.backend.entity.AppUser;
import com.coachingplatform.backend.repository.AppUserRepository;
import com.coachingplatform.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isActive())
            throw new DisabledException("Account is deactivated");

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash()))
            throw new BadCredentialsException("Invalid email or password");

        String coachingId = user.getCoaching() != null
                ? user.getCoaching().getId() : null;

        String accessToken  = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole(), coachingId);
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .name(user.getName())
                .role(user.getRole().name())
                .coachingId(coachingId)
                .build();
    }
}