package com.smartlearn.dto;

import jakarta.validation.constraints.NotBlank;

public record QuizRequest(
        @NotBlank String title,
        @NotBlank String description
) {
}
