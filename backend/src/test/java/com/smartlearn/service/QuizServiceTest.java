package com.smartlearn.service;

import com.smartlearn.dto.QuizAnswerRequest;
import com.smartlearn.dto.QuizAttemptResponse;
import com.smartlearn.dto.InstructorQuizAttemptResponse;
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
import java.time.Instant;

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
        when(quiz.getMaxAttempts()).thenReturn(null);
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
    void submitAttemptRejectsSubmissionAfterAttemptLimit() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getCourse()).thenReturn(course);
        when(quiz.getMaxAttempts()).thenReturn(1);
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);
        when(attemptRepository.countByStudent_IdAndQuiz_Id(1L, 3L)).thenReturn(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> quizService.submitAttempt(
                        "student@example.com",
                        3L,
                        List.of(new QuizAnswerRequest(10L, QuestionOption.A))));

        assertEquals("Maximum quiz attempts reached", exception.getMessage());
        verify(attemptRepository, never()).save(any(QuizAttempt.class));
    }

    @Test
    void submitAttemptRejectsQuizBeforeAvailabilityWindow() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getCourse()).thenReturn(course);
        when(quiz.getAvailableFrom()).thenReturn(Instant.now().plusSeconds(3600));
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> quizService.submitAttempt(
                        "student@example.com",
                        3L,
                        List.of(new QuizAnswerRequest(10L, QuestionOption.A))));

        assertEquals("Quiz is not available yet", exception.getMessage());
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

    @Test
    void getInstructorAttemptsReturnsResultsForOwnedQuiz() {
        User instructor = mock(User.class);
        when(instructor.getId()).thenReturn(1L);
        when(instructor.getRole()).thenReturn(UserRole.INSTRUCTOR);
        User student = mock(User.class);
        when(student.getId()).thenReturn(2L);
        when(student.getName()).thenReturn("Student Name");
        when(student.getEmail()).thenReturn("student@example.com");
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(4L);
        when(course.getInstructor()).thenReturn(instructor);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getCourse()).thenReturn(course);
        QuizAttempt attempt = mock(QuizAttempt.class);
        when(attempt.getId()).thenReturn(20L);
        when(attempt.getStudent()).thenReturn(student);
        when(attempt.getScore()).thenReturn(2);
        when(attempt.getTotalQuestions()).thenReturn(3);

        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(courseRepository.findById(4L)).thenReturn(Optional.of(course));
        when(attemptRepository.findByQuiz_IdOrderBySubmittedAtDesc(3L)).thenReturn(List.of(attempt));

        List<InstructorQuizAttemptResponse> results =
                quizService.getInstructorAttempts("instructor@example.com", 3L);

        assertEquals(1, results.size());
        assertEquals("Student Name", results.get(0).studentName());
        assertEquals("student@example.com", results.get(0).studentEmail());
        assertEquals(2, results.get(0).score());
        assertEquals(3, results.get(0).totalQuestions());
    }

    @Test
    void getInstructorAttemptsRejectsQuizNotOwnedByInstructor() {
        User instructor = mock(User.class);
        when(instructor.getId()).thenReturn(1L);
        when(instructor.getRole()).thenReturn(UserRole.INSTRUCTOR);
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(2L);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(4L);
        when(course.getInstructor()).thenReturn(owner);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getCourse()).thenReturn(course);

        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));
        when(quizRepository.findById(3L)).thenReturn(Optional.of(quiz));
        when(courseRepository.findById(4L)).thenReturn(Optional.of(course));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> quizService.getInstructorAttempts("instructor@example.com", 3L));

        assertEquals("You do not own this course", exception.getMessage());
        verify(attemptRepository, never()).findByQuiz_IdOrderBySubmittedAtDesc(3L);
    }

    private QuizQuestion question(Long id, QuestionOption correctOption) {
        QuizQuestion question = mock(QuizQuestion.class);
        when(question.getId()).thenReturn(id);
        when(question.getCorrectOption()).thenReturn(correctOption);
        return question;
    }
}
