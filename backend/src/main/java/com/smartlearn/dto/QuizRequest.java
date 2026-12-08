package com.smartlearn.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record QuizRequest(
        @NotBlank String title,
        @NotBlank String description,
        @Positive Integer maxAttempts,
        Instant availableFrom,
        Instant availableUntil
) {
}
