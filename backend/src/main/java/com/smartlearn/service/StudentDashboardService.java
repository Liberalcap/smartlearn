package com.smartlearn.service;

import com.smartlearn.dto.StudentDashboardResponse;
import com.smartlearn.entity.Enrollment;
import com.smartlearn.entity.QuizAttempt;
import com.smartlearn.entity.User;
import com.smartlearn.entity.UserRole;
import com.smartlearn.repository.EnrollmentRepository;
import com.smartlearn.repository.LessonProgressRepository;
import com.smartlearn.repository.LessonRepository;
import com.smartlearn.repository.QuizAttemptRepository;
import com.smartlearn.repository.QuizRepository;
import com.smartlearn.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudentDashboardService {

    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public StudentDashboardService(
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository,
            LessonRepository lessonRepository,
            LessonProgressRepository lessonProgressRepository,
            QuizRepository quizRepository,
            QuizAttemptRepository quizAttemptRepository) {
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getDashboard(String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        if (student.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException("Only students can view the student dashboard");
        }

        List<StudentDashboardResponse.EnrolledCourse> courses = enrollmentRepository
                .findByStudentId(student.getId())
                .stream()
                .map(enrollment -> toEnrolledCourse(student, enrollment))
                .toList();
        return new StudentDashboardResponse(courses);
    }

    private StudentDashboardResponse.EnrolledCourse toEnrolledCourse(User student, Enrollment enrollment) {
        Long courseId = enrollment.getCourse().getId();
        long totalLessons = lessonRepository.countByCourseId(courseId);
        long completedLessons = lessonProgressRepository
                .countByStudentIdAndLessonCourseId(student.getId(), courseId);

        List<QuizAttempt> attempts = quizAttemptRepository
                .findByStudent_IdAndQuiz_Course_IdOrderBySubmittedAtDesc(student.getId(), courseId);
        Map<Long, List<QuizAttempt>> attemptsByQuiz = attempts.stream()
                .collect(Collectors.groupingBy(attempt -> attempt.getQuiz().getId()));

        List<StudentDashboardResponse.QuizSummary> quizzes = quizRepository
                .findByCourseIdOrderByIdAsc(courseId)
                .stream()
                .map(quiz -> StudentDashboardResponse.QuizSummary.from(
                        quiz,
                        attemptsByQuiz.getOrDefault(quiz.getId(), List.of())))
                .toList();

        return StudentDashboardResponse.EnrolledCourse.from(
                enrollment.getCourse(),
                enrollment.isCompleted(),
                completedLessons,
                totalLessons,
                quizzes);
    }
}
