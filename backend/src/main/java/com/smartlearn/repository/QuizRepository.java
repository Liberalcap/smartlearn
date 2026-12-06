package com.smartlearn.repository;

import com.smartlearn.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCourseIdOrderByIdAsc(Long courseId);

    Optional<Quiz> findByIdAndCourseId(Long quizId, Long courseId);
}
