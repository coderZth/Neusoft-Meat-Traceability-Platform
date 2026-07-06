package com.example.meattracebackend.entity;

import com.example.meattracebackend.common.UserRole;

public record UserAccount(
        String username,
        String password,
        String name,
        UserRole role,
        String enterprise
) {
}
