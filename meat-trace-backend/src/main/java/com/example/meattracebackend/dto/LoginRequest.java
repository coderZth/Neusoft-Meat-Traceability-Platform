package com.example.meattracebackend.dto;

import com.example.meattracebackend.common.UserRole;
import jakarta.validation.constraints.NotNull;

public record LoginRequest(
        String username,
        String password,
        @NotNull UserRole role
) {
}
