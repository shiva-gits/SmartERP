package com.smartERP.Backend.DTOs;

import com.smartERP.Backend.Entities.User.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AuthDTO {

    public record RegisterRequest(
            @NotBlank(message = "Username is required!") @Size(min = 3, max = 60) String username,

            @NotBlank(message = "Email is required!") @Email(message = "Valid email is required!") String email,

            @NotBlank(message = "Password is required!") @Size(min = 6, max = 100) String password,

            String fullName,
            Role role) {
    }

    public record LoginRequest(
            @NotBlank(message = "Email is required!") @Email(message = "Valid email is required!") String email,

            @NotBlank(message = "Password is required!") String password) {
    }

    public record AuthResponse(
            String token,
            String tokenType,
            long userId,
            String username,
            String email,
            String fullName,
            Role role,
            String nextScreen,
            LocalDateTime authenticatedAt,
            String message) {
    }

}
