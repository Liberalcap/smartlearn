package com.smartlearn.dto;

import com.smartlearn.entity.QuestionOption;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QuizQuestionRequest(
        @NotBlank String questionText,
        @NotBlank String optionA,
        @NotBlank String optionB,
        @NotBlank String optionC,
        @NotBlank String optionD,
        @NotNull QuestionOption correctOption,
        @NotNull @Min(1) Integer position
) {
}
