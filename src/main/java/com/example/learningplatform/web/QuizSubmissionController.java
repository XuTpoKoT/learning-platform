package com.example.learningplatform.web;

import com.example.learningplatform.api.model.QuizSubmissionResponse;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quiz-submissions")
@RequiredArgsConstructor
public class QuizSubmissionController {

    private final QuizService quizService;

    @GetMapping("/{id}")
    public QuizSubmissionResponse findById(@PathVariable Long id) {
        return quizService.findSubmission(id);
    }

    @GetMapping
    public List<QuizSubmissionResponse> findAll(
            @RequestParam(required = false) Long quizId,
            @RequestParam(required = false) Long studentId
    ) {
        if (quizId != null) {
            return quizService.findSubmissionsByQuiz(quizId);
        }
        if (studentId != null) {
            return quizService.findSubmissionsByStudent(studentId);
        }
        throw new BadRequestException("Either quizId or studentId must be provided");
    }
}
