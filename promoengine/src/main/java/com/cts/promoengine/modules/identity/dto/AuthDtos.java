package com.cts.promoengine.modules.identity.dto;

import com.cts.promoengine.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AuthDtos {

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AdminCreateUserRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotNull Role role,
            String phone
    ) {}

    public record CustomerSignupRequest(
            @NotBlank String name,
            @Email @NotBlank String email,
            @NotBlank String password,
            @NotNull Integer age,
            String phone
    ) {}

    public record AuthResponse(
            String token,
            String name,
            Role role
    ) {}
}

