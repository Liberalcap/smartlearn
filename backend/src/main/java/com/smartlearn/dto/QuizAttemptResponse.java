package com.smartlearn.dto;

import com.smartlearn.entity.QuizAttempt;
import com.smartlearn.entity.QuizAttemptAnswer;
import com.smartlearn.entity.QuestionOption;

import java.time.Instant;
import java.util.List;

public record QuizAttemptResponse(
        Long id,
        Long quizId,
        Integer score,
        Integer totalQuestions,
        Instant submittedAt,
        List<QuizAnswerResultResponse> answers
) {
    public static QuizAttemptResponse from(QuizAttempt attempt, List<QuizAttemptAnswer> answers) {
        return new QuizAttemptResponse(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getScore(),
                attempt.getTotalQuestions(),
                attempt.getSubmittedAt(),
                answers.stream().map(QuizAnswerResultResponse::from).toList());
    }

    public record QuizAnswerResultResponse(
            Long questionId,
            QuestionOption selectedOption,
            QuestionOption correctOption,
            boolean correct
    ) {
        private static QuizAnswerResultResponse from(QuizAttemptAnswer answer) {
            return new QuizAnswerResultResponse(
                    answer.getQuestion().getId(),
                    answer.getSelectedOption(),
                    answer.getQuestion().getCorrectOption(),
                    answer.isCorrect());
        }
    }
}
