package com.example.learningplatform.repository;

import com.example.learningplatform.domain.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

    List<QuizAnswer> findByQuizSubmissionId(Long quizSubmissionId);
}
