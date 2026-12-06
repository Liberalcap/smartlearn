package com.smartlearn.service;

import com.smartlearn.dto.QuizQuestionResponse;
import com.smartlearn.dto.QuizResponse;
import com.smartlearn.entity.Course;
import com.smartlearn.entity.QuestionOption;
import com.smartlearn.entity.Quiz;
import com.smartlearn.entity.QuizQuestion;
import com.smartlearn.entity.User;
import com.smartlearn.entity.UserRole;
import com.smartlearn.repository.CourseRepository;
import com.smartlearn.repository.EnrollmentRepository;
import com.smartlearn.repository.QuizQuestionRepository;
import com.smartlearn.repository.QuizRepository;
import com.smartlearn.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public QuizService(
            QuizRepository quizRepository,
            QuizQuestionRepository questionRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public Quiz createQuiz(String instructorEmail, Long courseId, String title, String description) {
        Course course = findOwnedCourse(instructorEmail, courseId);
        return quizRepository.save(new Quiz(title, description, course));
    }

    public QuizQuestion createQuestion(
            String instructorEmail,
            Long quizId,
            String questionText,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            QuestionOption correctOption,
            Integer position) {
        Quiz quiz = findOwnedQuiz(instructorEmail, quizId);
        if (questionRepository.existsByQuizIdAndPosition(quizId, position)) {
            throw new IllegalArgumentException("Question position already exists in this quiz");
        }

        return questionRepository.save(new QuizQuestion(
                questionText, optionA, optionB, optionC, optionD, correctOption, position, quiz));
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> getCourseQuizzes(String email, Long courseId) {
        User user = findUser(email);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        authorizeQuizRead(user, course);

        return quizRepository.findByCourseIdOrderByIdAsc(courseId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuizResponse getQuiz(String email, Long courseId, Long quizId) {
        User user = findUser(email);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        authorizeQuizRead(user, course);
        Quiz quiz = quizRepository.findByIdAndCourseId(quizId, courseId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        return toResponse(quiz);
    }

    private QuizResponse toResponse(Quiz quiz) {
        List<QuizQuestionResponse> questions = questionRepository
                .findByQuizIdOrderByPositionAsc(quiz.getId())
                .stream()
                .map(QuizQuestionResponse::from)
                .toList();
        return QuizResponse.from(quiz, questions);
    }

    private void authorizeQuizRead(User user, Course course) {
        if (user.getRole() == UserRole.INSTRUCTOR
                && course.getInstructor().getId().equals(user.getId())) {
            return;
        }
        if (user.getRole() == UserRole.STUDENT
                && enrollmentRepository.existsByStudentIdAndCourseId(user.getId(), course.getId())) {
            return;
        }
        throw new IllegalArgumentException("You are not allowed to access quizzes for this course");
    }

    private Quiz findOwnedQuiz(String instructorEmail, Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        findOwnedCourse(instructorEmail, quiz.getCourse().getId());
        return quiz;
    }

    private Course findOwnedCourse(String instructorEmail, Long courseId) {
        User instructor = findUser(instructorEmail);
        if (instructor.getRole() != UserRole.INSTRUCTOR) {
            throw new IllegalArgumentException("Only instructors can manage quizzes");
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        if (!course.getInstructor().getId().equals(instructor.getId())) {
            throw new IllegalArgumentException("You do not own this course");
        }
        return course;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
