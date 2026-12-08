package com.smartlearn.repository;

import com.smartlearn.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByStudent_IdAndQuiz_IdOrderBySubmittedAtDesc(Long studentId, Long quizId);

    List<QuizAttempt> findByQuiz_IdOrderBySubmittedAtDesc(Long quizId);

    List<QuizAttempt> findByStudent_IdAndQuiz_Course_IdOrderBySubmittedAtDesc(
            Long studentId,
            Long courseId);

    long countByStudent_IdAndQuiz_Id(Long studentId, Long quizId);
}
