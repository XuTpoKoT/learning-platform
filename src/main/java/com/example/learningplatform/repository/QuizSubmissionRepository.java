package com.example.learningplatform.repository;

import com.example.learningplatform.domain.QuizSubmission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {

    List<QuizSubmission> findByQuizId(Long quizId);

    List<QuizSubmission> findByStudentId(Long studentId);

    List<QuizSubmission> findByQuizIdAndStudentId(Long quizId, Long studentId);

    @EntityGraph(attributePaths = {"answers", "answers.question", "answers.selectedOption"})
    Optional<QuizSubmission> findWithAnswersById(Long id);
}
