package com.smartlearn.dto;

import com.smartlearn.entity.QuizAttempt;

import java.time.Instant;

public record InstructorQuizAttemptResponse(
        Long attemptId,
        Long studentId,
        String studentName,
        String studentEmail,
        Integer score,
        Integer totalQuestions,
        Instant submittedAt
) {
    public static InstructorQuizAttemptResponse from(QuizAttempt attempt) {
        return new InstructorQuizAttemptResponse(
                attempt.getId(),
                attempt.getStudent().getId(),
                attempt.getStudent().getName(),
                attempt.getStudent().getEmail(),
                attempt.getScore(),
                attempt.getTotalQuestions(),
                attempt.getSubmittedAt());
    }
}
