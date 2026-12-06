package com.smartlearn.service;

import com.smartlearn.dto.QuizAnswerRequest;
import com.smartlearn.dto.QuizAttemptResponse;
import com.smartlearn.entity.Course;
import com.smartlearn.entity.QuestionOption;
import com.smartlearn.entity.Quiz;
import com.smartlearn.entity.QuizAttempt;
import com.smartlearn.entity.QuizQuestion;
import com.smartlearn.entity.User;
import com.smartlearn.entity.UserRole;
import com.smartlearn.repository.CourseRepository;
import com.smartlearn.repository.EnrollmentRepository;
import com.smartlearn.repository.QuizAttemptAnswerRepository;
import com.smartlearn.repository.QuizAttemptRepository;
import com.smartlearn.repository.QuizQuestionRepository;
import com.smartlearn.repository.QuizRepository;
import com.smartlearn.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizQuestionRepository questionRepository;

    @Mock
    private QuizAttemptRepository attemptRepository;

    @Mock
    private QuizAttemptAnswerRepository attemptAnswerRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private QuizService quizService;

    @Test
    void submitAttemptPersistsAnswersAndCalculatesScore() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getId()).thenReturn(3L);
        when(quiz.getCourse()).thenReturn(course);
        QuizQuestion firstQuestion = question(10L, QuestionOption.A);
        QuizQuestion secondQuestion = question(11L, QuestionOption.C);

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);
        when(questionRepository.findByQuizIdOrderByPositionAsc(3L))
                .thenReturn(List.of(firstQuestion, secondQuestion));
        when(attemptRepository.save(any(QuizAttempt.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(attemptAnswerRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        QuizAttemptResponse response = quizService.submitAttempt(
                "student@example.com",
                3L,
                List.of(
                        new QuizAnswerRequest(10L, QuestionOption.A),
                        new QuizAnswerRequest(11L, QuestionOption.D)));

        assertEquals(1, response.score());
        assertEquals(2, response.totalQuestions());
        assertEquals(2, response.answers().size());
        assertEquals(QuestionOption.A, response.answers().get(0).correctOption());
        assertEquals(QuestionOption.D, response.answers().get(1).selectedOption());
        assertFalse(response.answers().get(1).correct());
        verify(attemptRepository).save(any(QuizAttempt.class));
        verify(attemptAnswerRepository).saveAll(anyList());
    }

    @Test
    void submitAttemptRejectsStudentNotEnrolledInQuizCourse() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getCourse()).thenReturn(course);
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> quizService.submitAttempt(
                        "student@example.com",
                        3L,
                        List.of(new QuizAnswerRequest(10L, QuestionOption.A))));

        assertEquals("Student is not enrolled in this course", exception.getMessage());
        verify(attemptRepository, never()).save(any(QuizAttempt.class));
    }

    @Test
    void getStudentAttemptsReturnsOnlyThatStudentsQuizHistory() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getCourse()).thenReturn(course);
        QuizAttempt attempt = mock(QuizAttempt.class);
        when(attempt.getId()).thenReturn(20L);
        when(attempt.getQuiz()).thenReturn(quiz);
        when(attempt.getScore()).thenReturn(2);
        when(attempt.getTotalQuestions()).thenReturn(3);

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);
        when(attemptRepository.findByStudent_IdAndQuiz_IdOrderBySubmittedAtDesc(1L, 3L))
                .thenReturn(List.of(attempt));
        when(attemptAnswerRepository.findByAttemptIdOrderByQuestionPositionAsc(20L)).thenReturn(List.of());

        List<QuizAttemptResponse> attempts = quizService.getStudentAttempts("student@example.com", 3L);

        assertEquals(1, attempts.size());
        assertEquals(2, attempts.get(0).score());
        assertEquals(3, attempts.get(0).totalQuestions());
        verify(attemptRepository).findByStudent_IdAndQuiz_IdOrderBySubmittedAtDesc(1L, 3L);
    }

    private QuizQuestion question(Long id, QuestionOption correctOption) {
        QuizQuestion question = mock(QuizQuestion.class);
        when(question.getId()).thenReturn(id);
        when(question.getCorrectOption()).thenReturn(correctOption);
        return question;
    }
}
