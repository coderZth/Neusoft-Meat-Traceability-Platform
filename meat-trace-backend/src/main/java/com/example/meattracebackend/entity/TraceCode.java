package com.example.meattracebackend.entity;

public record TraceCode(
        String code,
        String product,
        String retailBatch,
        String shop,
        String createdAt,
        String status
) {
}
