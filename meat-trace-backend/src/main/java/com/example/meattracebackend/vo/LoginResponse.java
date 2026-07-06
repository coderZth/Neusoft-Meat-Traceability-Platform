package com.example.meattracebackend.vo;

import com.example.meattracebackend.common.UserRole;

import java.util.List;

public record LoginResponse(
        String token,
        String name,
        UserRole role,
        String roleLabel,
        String enterprise,
        String homePath,
        List<String> menus
) {
}
