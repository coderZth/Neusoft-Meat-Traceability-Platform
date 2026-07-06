package com.example.meattracebackend.entity;

public record BatchRecord(
        String type,
        String code,
        String upstreamCode,
        String enterprise,
        String product,
        String date,
        String quantity,
        String check,
        String next
) {
}
