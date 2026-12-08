package com.smartlearn.service;

import com.smartlearn.entity.Course;
import com.smartlearn.entity.Lesson;
import com.smartlearn.entity.User;
import com.smartlearn.repository.CourseRepository;
import com.smartlearn.repository.LessonProgressRepository;
import com.smartlearn.repository.LessonRepository;
import com.smartlearn.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final LessonProgressService lessonProgressService;

    public LessonService(
            LessonRepository lessonRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            LessonProgressRepository lessonProgressRepository,
            LessonProgressService lessonProgressService) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.lessonProgressService = lessonProgressService;
    }

    @Transactional
    public Lesson createLesson(
            String instructorEmail,
            Long courseId,
            String title,
            String content,
            Integer position) {
        Course course = findOwnedCourse(instructorEmail, courseId);
        Lesson lesson = new Lesson(title, content, position, course);
        Lesson savedLesson = lessonRepository.save(lesson);
        lessonProgressService.refreshCourseCompletion(courseId);
        return savedLesson;
    }

    public List<Lesson> getLessonsForCourse(Long courseId) {
        courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        return lessonRepository.findByCourseIdOrderByPositionAsc(courseId);
    }

    public Lesson updateLesson(
            String instructorEmail,
            Long courseId,
            Long lessonId,
            String title,
            String content,
            Integer position) {
        findOwnedCourse(instructorEmail, courseId);
        Lesson lesson = lessonRepository.findByIdAndCourseId(lessonId, courseId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));

        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setPosition(position);
        return lessonRepository.save(lesson);
    }

    @Transactional
    public void deleteLesson(String instructorEmail, Long courseId, Long lessonId) {
        findOwnedCourse(instructorEmail, courseId);
        Lesson lesson = lessonRepository.findByIdAndCourseId(lessonId, courseId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));
        lessonProgressRepository.deleteByLessonId(lessonId);
        lessonRepository.delete(lesson);
        lessonProgressService.refreshCourseCompletion(courseId);
    }

    private Course findOwnedCourse(String instructorEmail, Long courseId) {
        User instructor = userRepository.findByEmail(instructorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new IllegalArgumentException("You do not own this course");
        }

        return course;
    }
}
