package com.example.meattracebackend.dto;

import jakarta.validation.constraints.NotBlank;

public record BatchCreateRequest(
        String upstreamCode,
        @NotBlank String code,
        @NotBlank String enterprise,
        @NotBlank String product,
        @NotBlank String date,
        @NotBlank String quantity,
        @NotBlank String check,
        @NotBlank String next
) {
}
