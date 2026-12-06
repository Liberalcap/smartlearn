package com.smartlearn.dto;

import com.smartlearn.entity.QuestionOption;
import jakarta.validation.constraints.NotNull;

public record QuizAnswerRequest(
        @NotNull Long questionId,
        @NotNull QuestionOption selectedOption
) {
}
