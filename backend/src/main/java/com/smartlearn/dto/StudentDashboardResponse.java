package com.smartlearn.dto;

import com.smartlearn.entity.Course;
import com.smartlearn.entity.Quiz;
import com.smartlearn.entity.QuizAttempt;

import java.time.Instant;
import java.util.List;

public record StudentDashboardResponse(List<EnrolledCourse> courses) {

    public record EnrolledCourse(
            Long courseId,
            String courseTitle,
            boolean completed,
            long completedLessons,
            long totalLessons,
            int progressPercentage,
            List<QuizSummary> quizzes
    ) {
        public static EnrolledCourse from(
                Course course,
                boolean completed,
                long completedLessons,
                long totalLessons,
                List<QuizSummary> quizzes) {
            int percentage = totalLessons == 0
                    ? 0
                    : (int) Math.round((completedLessons * 100.0) / totalLessons);
            return new EnrolledCourse(
                    course.getId(),
                    course.getTitle(),
                    completed,
                    completedLessons,
                    totalLessons,
                    percentage,
                    quizzes);
        }
    }

    public record QuizSummary(
            Long quizId,
            String title,
            long attempts,
            Integer latestScore,
            Integer totalQuestions,
            Instant latestSubmittedAt
    ) {
        public static QuizSummary from(Quiz quiz, List<QuizAttempt> attempts) {
            QuizAttempt latestAttempt = attempts.isEmpty() ? null : attempts.get(0);
            return new QuizSummary(
                    quiz.getId(),
                    quiz.getTitle(),
                    attempts.size(),
                    latestAttempt == null ? null : latestAttempt.getScore(),
                    latestAttempt == null ? null : latestAttempt.getTotalQuestions(),
                    latestAttempt == null ? null : latestAttempt.getSubmittedAt());
        }
    }
}
