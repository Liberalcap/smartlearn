package com.smartlearn.service;

import com.smartlearn.dto.InstructorCourseProgressResponse;
import com.smartlearn.entity.Course;
import com.smartlearn.entity.Enrollment;
import com.smartlearn.entity.Lesson;
import com.smartlearn.entity.LessonProgress;
import com.smartlearn.entity.User;
import com.smartlearn.entity.UserRole;
import com.smartlearn.repository.CourseRepository;
import com.smartlearn.repository.EnrollmentRepository;
import com.smartlearn.repository.LessonProgressRepository;
import com.smartlearn.repository.LessonRepository;
import com.smartlearn.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

@ExtendWith(MockitoExtension.class)
class LessonProgressServiceTest {

    @Mock
    private LessonProgressRepository lessonProgressRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LessonProgressService lessonProgressService;

    @Test
    void instructorProgressIncludesAllEnrolledStudentsAndCompletionPercentages() {
        User instructor = user(1L);
        when(instructor.getRole()).thenReturn(UserRole.INSTRUCTOR);
        User firstStudent = user(2L);
        when(firstStudent.getName()).thenReturn("First Student");
        when(firstStudent.getEmail()).thenReturn("first@example.com");
        User secondStudent = user(3L);
        when(secondStudent.getName()).thenReturn("Second Student");
        when(secondStudent.getEmail()).thenReturn("second@example.com");
        Course course = mock(Course.class);
        when(course.getInstructor()).thenReturn(instructor);
        Enrollment firstEnrollment = enrollment(firstStudent);
        Enrollment secondEnrollment = enrollment(secondStudent);
        LessonProgress completedLesson = mock(LessonProgress.class);
        when(completedLesson.getStudent()).thenReturn(firstStudent);

        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));
        when(courseRepository.findById(4L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourseIdOrderByIdAsc(4L))
                .thenReturn(List.of(firstEnrollment, secondEnrollment));
        when(lessonRepository.findByCourseIdOrderByPositionAsc(4L))
                .thenReturn(List.of(mock(Lesson.class), mock(Lesson.class)));
        when(lessonProgressRepository.findByLessonCourseId(4L)).thenReturn(List.of(completedLesson));

        List<InstructorCourseProgressResponse> result =
                lessonProgressService.getInstructorCourseProgress("instructor@example.com", 4L);

        assertEquals(2, result.size());
        assertEquals("First Student", result.get(0).studentName());
        assertEquals(1, result.get(0).completedLessons());
        assertEquals(2, result.get(0).totalLessons());
        assertEquals(50, result.get(0).percentage());
        assertEquals("Second Student", result.get(1).studentName());
        assertEquals(0, result.get(1).completedLessons());
        assertEquals(0, result.get(1).percentage());
    }

    @Test
    void instructorProgressRejectsCourseOwnedByAnotherInstructor() {
        User instructor = user(1L);
        when(instructor.getRole()).thenReturn(UserRole.INSTRUCTOR);
        User owner = user(2L);
        Course course = mock(Course.class);
        when(course.getInstructor()).thenReturn(owner);
        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));
        when(courseRepository.findById(4L)).thenReturn(Optional.of(course));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> lessonProgressService.getInstructorCourseProgress("instructor@example.com", 4L));

        assertEquals("You do not own this course", exception.getMessage());
        verify(enrollmentRepository, never()).findByCourseIdOrderByIdAsc(4L);
    }

    @Test
    void completingFinalLessonMarksEnrollmentComplete() {
        User student = user(2L);
        when(student.getRole()).thenReturn(UserRole.STUDENT);
        Course course = mock(Course.class);
        when(course.getId()).thenReturn(4L);
        Lesson lesson = mock(Lesson.class);
        when(lesson.getCourse()).thenReturn(course);
        Enrollment enrollment = mock(Enrollment.class);
        when(enrollment.getStudent()).thenReturn(student);
        when(enrollment.getCourse()).thenReturn(course);
        LessonProgress savedProgress = mock(LessonProgress.class);

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(lessonRepository.findById(10L)).thenReturn(Optional.of(lesson));
        when(enrollmentRepository.findByStudentIdAndCourseId(2L, 4L))
                .thenReturn(Optional.of(enrollment));
        when(lessonProgressRepository.existsByStudentIdAndLessonId(2L, 10L)).thenReturn(false);
        when(lessonProgressRepository.save(any(LessonProgress.class))).thenReturn(savedProgress);
        when(lessonRepository.countByCourseId(4L)).thenReturn(2L);
        when(lessonProgressRepository.countByStudentIdAndLessonCourseId(2L, 4L)).thenReturn(2L);

        LessonProgress result = lessonProgressService.completeLesson("student@example.com", 10L);

        assertEquals(savedProgress, result);
        verify(enrollment).setCompleted(true);
    }

    private User user(Long id) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id);
        return user;
    }

    private Enrollment enrollment(User student) {
        Enrollment enrollment = mock(Enrollment.class);
        when(enrollment.getStudent()).thenReturn(student);
        return enrollment;
    }
}
