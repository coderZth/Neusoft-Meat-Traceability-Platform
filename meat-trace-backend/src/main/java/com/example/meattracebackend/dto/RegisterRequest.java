package com.example.meattracebackend.dto;

import com.example.meattracebackend.common.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String confirmPassword,
        @NotBlank String name,
        @NotNull UserRole role,
        @NotBlank String enterprise
) {
}
