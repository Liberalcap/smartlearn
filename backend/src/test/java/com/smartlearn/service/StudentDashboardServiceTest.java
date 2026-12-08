package com.smartlearn.service;

import com.smartlearn.dto.StudentDashboardResponse;
import com.smartlearn.entity.Course;
import com.smartlearn.entity.Enrollment;
import com.smartlearn.entity.Quiz;
import com.smartlearn.entity.QuizAttempt;
import com.smartlearn.entity.User;
import com.smartlearn.entity.UserRole;
import com.smartlearn.repository.EnrollmentRepository;
import com.smartlearn.repository.LessonProgressRepository;
import com.smartlearn.repository.LessonRepository;
import com.smartlearn.repository.QuizAttemptRepository;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentDashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private LessonProgressRepository lessonProgressRepository;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private StudentDashboardService studentDashboardService;

    @Test
    void getDashboardSummarizesCourseProgressAndLatestQuizAttempt() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        when(course.getTitle()).thenReturn("Java Basics");
        Enrollment enrollment = mock(Enrollment.class);
        when(enrollment.getCourse()).thenReturn(course);
        when(enrollment.isCompleted()).thenReturn(true);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getId()).thenReturn(3L);
        when(quiz.getTitle()).thenReturn("Java Quiz");
        QuizAttempt attempt = mock(QuizAttempt.class);
        when(attempt.getQuiz()).thenReturn(quiz);
        when(attempt.getScore()).thenReturn(4);
        when(attempt.getTotalQuestions()).thenReturn(5);

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment));
        when(lessonRepository.countByCourseId(2L)).thenReturn(4L);
        when(lessonProgressRepository.countByStudentIdAndLessonCourseId(1L, 2L)).thenReturn(2L);
        when(quizAttemptRepository.findByStudent_IdAndQuiz_Course_IdOrderBySubmittedAtDesc(1L, 2L))
                .thenReturn(List.of(attempt));
        when(quizRepository.findByCourseIdOrderByIdAsc(2L)).thenReturn(List.of(quiz));

        StudentDashboardResponse dashboard = studentDashboardService.getDashboard("student@example.com");

        assertEquals(1, dashboard.courses().size());
        StudentDashboardResponse.EnrolledCourse dashboardCourse = dashboard.courses().get(0);
        assertEquals("Java Basics", dashboardCourse.courseTitle());
        assertTrue(dashboardCourse.completed());
        assertEquals(2, dashboardCourse.completedLessons());
        assertEquals(4, dashboardCourse.totalLessons());
        assertEquals(50, dashboardCourse.progressPercentage());
        assertEquals(1, dashboardCourse.quizzes().size());
        assertEquals(1, dashboardCourse.quizzes().get(0).attempts());
        assertEquals(4, dashboardCourse.quizzes().get(0).latestScore());
        assertEquals(5, dashboardCourse.quizzes().get(0).totalQuestions());
    }

    @Test
    void getDashboardIncludesUnattemptedQuizzesAndZeroLessonProgress() {
        User student = mock(User.class);
        when(student.getId()).thenReturn(1L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(2L);
        Enrollment enrollment = mock(Enrollment.class);
        when(enrollment.getCourse()).thenReturn(course);
        Quiz quiz = mock(Quiz.class);
        when(quiz.getId()).thenReturn(3L);
        when(quiz.getTitle()).thenReturn("Java Quiz");

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment));
        when(lessonRepository.countByCourseId(2L)).thenReturn(0L);
        when(lessonProgressRepository.countByStudentIdAndLessonCourseId(1L, 2L)).thenReturn(0L);
        when(quizAttemptRepository.findByStudent_IdAndQuiz_Course_IdOrderBySubmittedAtDesc(1L, 2L))
                .thenReturn(List.of());
        when(quizRepository.findByCourseIdOrderByIdAsc(2L)).thenReturn(List.of(quiz));

        StudentDashboardResponse dashboard = studentDashboardService.getDashboard("student@example.com");
        StudentDashboardResponse.EnrolledCourse dashboardCourse = dashboard.courses().get(0);

        assertEquals(0, dashboardCourse.progressPercentage());
        assertEquals(0, dashboardCourse.quizzes().get(0).attempts());
        assertNull(dashboardCourse.quizzes().get(0).latestScore());
    }

    @Test
    void getDashboardRejectsNonStudentUsers() {
        User instructor = mock(User.class);
        when(instructor.getRole()).thenReturn(UserRole.INSTRUCTOR);
        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> studentDashboardService.getDashboard("instructor@example.com"));

        assertEquals("Only students can view the student dashboard", exception.getMessage());
    }
}
