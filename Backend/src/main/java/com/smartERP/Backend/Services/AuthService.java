package com.smartERP.Backend.Services;

import com.smartERP.Backend.Entities.User;
import com.smartERP.Backend.Entities.User.Role;
import com.smartERP.Backend.DTOs.AuthDTO;
import com.smartERP.Backend.Exceptions.ResourceNotFoundException;
import com.smartERP.Backend.Repository.UserRepository;
import com.smartERP.Backend.Security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        String cleanUsername = request.username().trim();
        String cleanEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("Username is already taken: " + cleanUsername);
        }

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email is already registered with the Id: " + cleanEmail);
        }

        String displayName = (request.fullName() != null && !request.fullName().isBlank()) ? request.fullName().trim()
                : cleanUsername;

        User user = User.builder()
                .username(cleanUsername)
                .email(cleanEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(displayName)
                .role(request.role() != null ? request.role() : Role.STAFF)
                .active(true)
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getEmail(), saved.getId(), saved.getRole().name());

        return new AuthDTO.AuthResponse(
                token,
                "Bearer",
                saved.getId(),
                saved.getUsername(),
                saved.getEmail(),
                saved.getFullName(),
                saved.getRole(),
                "/companies",
                LocalDateTime.now(),
                "REgistration successful. Proceed to Company Selection.");
    }

    @Transactional(readOnly = true)
    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        String cleanEmail = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!user.isActive()) {
            throw new IllegalArgumentException("User account is inactive!.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password!.");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getRole().name());

        return new AuthDTO.AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                "/companies",
                LocalDateTime.now(),
                "Login successful. Redirecting to Company Selection.");
    }

    @Transactional(readOnly = true)
    public User getUserEntity(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with the ID: " + userId));
    }
}
