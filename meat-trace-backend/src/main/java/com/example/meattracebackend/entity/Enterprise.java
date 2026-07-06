package com.example.meattracebackend.entity;

public record Enterprise(
        Long id,
        String name,
        String type,
        String contact,
        String phone,
        String status
) {
}
