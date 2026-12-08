package com.smartlearn.dto;

import com.smartlearn.entity.Quiz;

import java.time.Instant;
import java.util.List;

public record QuizResponse(
        Long id,
        Long courseId,
        String title,
        String description,
        Integer maxAttempts,
        Instant availableFrom,
        Instant availableUntil,
        List<QuizQuestionResponse> questions
) {
    public static QuizResponse from(Quiz quiz, List<QuizQuestionResponse> questions) {
        return new QuizResponse(
                quiz.getId(),
                quiz.getCourse().getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getMaxAttempts(),
                quiz.getAvailableFrom(),
                quiz.getAvailableUntil(),
                questions);
    }
}
