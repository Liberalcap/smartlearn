package com.smartlearn.service;

import com.smartlearn.dto.QuizAnswerRequest;
import com.smartlearn.dto.QuizAttemptResponse;
import com.smartlearn.dto.InstructorQuizAttemptResponse;
import com.smartlearn.dto.QuizQuestionResponse;
import com.smartlearn.dto.QuizResponse;
import com.smartlearn.entity.Course;
import com.smartlearn.entity.QuestionOption;
import com.smartlearn.entity.Quiz;
import com.smartlearn.entity.QuizAttempt;
import com.smartlearn.entity.QuizAttemptAnswer;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptAnswerRepository attemptAnswerRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public QuizService(
            QuizRepository quizRepository,
            QuizQuestionRepository questionRepository,
            QuizAttemptRepository attemptRepository,
            QuizAttemptAnswerRepository attemptAnswerRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public Quiz createQuiz(
            String instructorEmail,
            Long courseId,
            String title,
            String description,
            Integer maxAttempts,
            Instant availableFrom,
            Instant availableUntil) {
        if (availableFrom != null && availableUntil != null && !availableFrom.isBefore(availableUntil)) {
            throw new IllegalArgumentException("Quiz availability start must be before its end");
        }
        Course course = findOwnedCourse(instructorEmail, courseId);
        return quizRepository.save(new Quiz(
                title, description, course, maxAttempts, availableFrom, availableUntil));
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

    @Transactional
    public QuizAttemptResponse submitAttempt(
            String studentEmail,
            Long quizId,
            List<QuizAnswerRequest> submittedAnswers) {
        User student = findStudent(studentEmail);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        if (!enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), quiz.getCourse().getId())) {
            throw new IllegalArgumentException("Student is not enrolled in this course");
        }
        Instant now = Instant.now();
        if (quiz.getAvailableFrom() != null && now.isBefore(quiz.getAvailableFrom())) {
            throw new IllegalArgumentException("Quiz is not available yet");
        }
        if (quiz.getAvailableUntil() != null && !now.isBefore(quiz.getAvailableUntil())) {
            throw new IllegalArgumentException("Quiz is no longer available");
        }
        if (quiz.getMaxAttempts() != null
                && attemptRepository.countByStudent_IdAndQuiz_Id(student.getId(), quizId) >= quiz.getMaxAttempts()) {
            throw new IllegalArgumentException("Maximum quiz attempts reached");
        }

        List<QuizQuestion> questions = questionRepository.findByQuizIdOrderByPositionAsc(quizId);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException("Quiz has no questions");
        }
        if (submittedAnswers.size() != questions.size()) {
            throw new IllegalArgumentException("An answer is required for every question");
        }

        Map<Long, QuizAnswerRequest> answersByQuestionId = submittedAnswers.stream()
                .collect(Collectors.toMap(
                        QuizAnswerRequest::questionId,
                        Function.identity(),
                        (first, duplicate) -> {
                            throw new IllegalArgumentException("Duplicate answer for a question");
                        }));

        int score = 0;
        for (QuizQuestion question : questions) {
            QuizAnswerRequest answer = answersByQuestionId.get(question.getId());
            if (answer == null) {
                throw new IllegalArgumentException("An answer is required for every question");
            }
            boolean correct = answer.selectedOption() == question.getCorrectOption();
            if (correct) {
                score++;
            }
        }

        QuizAttempt attempt = attemptRepository.save(
                new QuizAttempt(student, quiz, score, questions.size(), now));
        List<QuizAttemptAnswer> savedAnswers = new ArrayList<>();
        for (QuizQuestion question : questions) {
            QuizAnswerRequest answer = answersByQuestionId.get(question.getId());
            savedAnswers.add(new QuizAttemptAnswer(
                        attempt,
                        question,
                        answer.selectedOption(),
                        answer.selectedOption() == question.getCorrectOption()));
        }
        savedAnswers = attemptAnswerRepository.saveAll(savedAnswers);
        return QuizAttemptResponse.from(attempt, savedAnswers);
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getStudentAttempts(String studentEmail, Long quizId) {
        User student = findStudent(studentEmail);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found"));
        if (!enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), quiz.getCourse().getId())) {
            throw new IllegalArgumentException("Student is not enrolled in this course");
        }

        return attemptRepository
                .findByStudent_IdAndQuiz_IdOrderBySubmittedAtDesc(student.getId(), quizId)
                .stream()
                .map(attempt -> QuizAttemptResponse.from(
                        attempt,
                        attemptAnswerRepository.findByAttemptIdOrderByQuestionPositionAsc(attempt.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InstructorQuizAttemptResponse> getInstructorAttempts(String instructorEmail, Long quizId) {
        findOwnedQuiz(instructorEmail, quizId);
        return attemptRepository.findByQuiz_IdOrderBySubmittedAtDesc(quizId)
                .stream()
                .map(InstructorQuizAttemptResponse::from)
                .toList();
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

    private User findStudent(String email) {
        User student = findUser(email);
        if (student.getRole() != UserRole.STUDENT) {
            throw new IllegalArgumentException("Only students can submit quiz attempts");
        }
        return student;
    }
}
