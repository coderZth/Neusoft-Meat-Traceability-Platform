package com.example.meattracebackend.dto;

import jakarta.validation.constraints.NotBlank;

public record TraceCodeCreateRequest(
        @NotBlank String product,
        @NotBlank String retailBatch,
        @NotBlank String shop
) {
}
