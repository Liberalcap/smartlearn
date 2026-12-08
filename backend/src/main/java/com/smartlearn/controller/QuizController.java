package com.smartlearn.controller;

import com.smartlearn.dto.ApiResponse;
import com.smartlearn.dto.InstructorQuizAttemptResponse;
import com.smartlearn.dto.QuizAttemptRequest;
import com.smartlearn.dto.QuizAttemptResponse;
import com.smartlearn.dto.QuizQuestionRequest;
import com.smartlearn.dto.QuizQuestionResponse;
import com.smartlearn.dto.QuizRequest;
import com.smartlearn.dto.QuizResponse;
import com.smartlearn.entity.Quiz;
import com.smartlearn.entity.QuizQuestion;
import com.smartlearn.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/courses/{courseId}/quizzes")
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(
            @PathVariable Long courseId,
            @Valid @RequestBody QuizRequest request,
            Authentication authentication) {
        Quiz quiz = quizService.createQuiz(
                authentication.getName(),
                courseId,
                request.title(),
                request.description(),
                request.maxAttempts(),
                request.availableFrom(),
                request.availableUntil());
        QuizResponse response = QuizResponse.from(quiz, List.of());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz created successfully", response));
    }

    @PostMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<ApiResponse<QuizQuestionResponse>> createQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody QuizQuestionRequest request,
            Authentication authentication) {
        QuizQuestion question = quizService.createQuestion(
                authentication.getName(),
                quizId,
                request.questionText(),
                request.optionA(),
                request.optionB(),
                request.optionC(),
                request.optionD(),
                request.correctOption(),
                request.position());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question created successfully", QuizQuestionResponse.from(question)));
    }

    @PostMapping("/quizzes/{quizId}/attempts")
    public ResponseEntity<ApiResponse<QuizAttemptResponse>> submitAttempt(
            @PathVariable Long quizId,
            @Valid @RequestBody QuizAttemptRequest request,
            Authentication authentication) {
        QuizAttemptResponse response = quizService.submitAttempt(
                authentication.getName(), quizId, request.answers());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Quiz attempt submitted successfully", response));
    }

    @GetMapping("/quizzes/{quizId}/attempts")
    public ApiResponse<List<QuizAttemptResponse>> getStudentAttempts(
            @PathVariable Long quizId,
            Authentication authentication) {
        return ApiResponse.success(
                "Quiz attempts retrieved successfully",
                quizService.getStudentAttempts(authentication.getName(), quizId));
    }

    @GetMapping("/instructor/quizzes/{quizId}/attempts")
    public ApiResponse<List<InstructorQuizAttemptResponse>> getInstructorAttempts(
            @PathVariable Long quizId,
            Authentication authentication) {
        return ApiResponse.success(
                "Quiz results retrieved successfully",
                quizService.getInstructorAttempts(authentication.getName(), quizId));
    }

    @GetMapping("/courses/{courseId}/quizzes")
    public ApiResponse<List<QuizResponse>> getCourseQuizzes(
            @PathVariable Long courseId,
            Authentication authentication) {
        return ApiResponse.success(
                "Quizzes retrieved successfully",
                quizService.getCourseQuizzes(authentication.getName(), courseId));
    }

    @GetMapping("/courses/{courseId}/quizzes/{quizId}")
    public ApiResponse<QuizResponse> getQuiz(
            @PathVariable Long courseId,
            @PathVariable Long quizId,
            Authentication authentication) {
        return ApiResponse.success(
                "Quiz retrieved successfully",
                quizService.getQuiz(authentication.getName(), courseId, quizId));
    }
}
