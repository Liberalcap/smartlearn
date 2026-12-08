package com.smartlearn.service;

import com.smartlearn.entity.Course;
import com.smartlearn.entity.Lesson;
import com.smartlearn.entity.User;
import com.smartlearn.repository.CourseRepository;
import com.smartlearn.repository.LessonProgressRepository;
import com.smartlearn.repository.LessonRepository;
import com.smartlearn.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LessonProgressRepository lessonProgressRepository;

    @Mock
    private LessonProgressService lessonProgressService;

    @InjectMocks
    private LessonService lessonService;

    @Test
    void addingLessonRefreshesCourseCompletion() {
        User instructor = mock(User.class);
        when(instructor.getId()).thenReturn(1L);
        Course course = mock(Course.class);
        when(course.getInstructor()).thenReturn(instructor);
        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));
        when(courseRepository.findById(4L)).thenReturn(Optional.of(course));
        when(lessonRepository.save(any(Lesson.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        lessonService.createLesson("instructor@example.com", 4L, "Lesson", "Content", 1);

        verify(lessonProgressService).refreshCourseCompletion(4L);
    }

    @Test
    void deletingLessonRemovesItsProgressAndRefreshesCourseCompletion() {
        User instructor = mock(User.class);
        when(instructor.getId()).thenReturn(1L);
        Course course = mock(Course.class);
        when(course.getInstructor()).thenReturn(instructor);
        Lesson lesson = mock(Lesson.class);
        when(userRepository.findByEmail("instructor@example.com")).thenReturn(Optional.of(instructor));
        when(courseRepository.findById(4L)).thenReturn(Optional.of(course));
        when(lessonRepository.findByIdAndCourseId(8L, 4L)).thenReturn(Optional.of(lesson));

        lessonService.deleteLesson("instructor@example.com", 4L, 8L);

        verify(lessonProgressRepository).deleteByLessonId(8L);
        verify(lessonRepository).delete(lesson);
        verify(lessonProgressService).refreshCourseCompletion(4L);
    }
}
