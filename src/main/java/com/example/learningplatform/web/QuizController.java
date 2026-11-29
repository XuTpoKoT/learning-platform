package com.example.learningplatform.web;

import com.example.learningplatform.api.model.QuestionCreateRequest;
import com.example.learningplatform.api.model.QuestionResponse;
import com.example.learningplatform.api.model.QuizResponse;
import com.example.learningplatform.api.model.QuizSubmitRequest;
import com.example.learningplatform.api.model.QuizSubmissionResponse;
import com.example.learningplatform.api.model.QuizUpdateRequest;
import com.example.learningplatform.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping("/{id}")
    public QuizResponse findById(@PathVariable Long id) {
        return quizService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public QuizResponse update(@PathVariable Long id, @Valid @RequestBody QuizUpdateRequest request) {
        return quizService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void delete(@PathVariable Long id) {
        quizService.delete(id);
    }

    @GetMapping("/{id}/questions")
    public List<QuestionResponse> findQuestions(@PathVariable Long id) {
        return quizService.findQuestions(id);
    }

    @PostMapping("/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public QuestionResponse addQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionCreateRequest request
    ) {
        return quizService.addQuestion(id, request);
    }

    @PostMapping("/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizSubmissionResponse submit(
            @PathVariable Long id,
            @RequestParam Long studentId,
            @Valid @RequestBody QuizSubmitRequest request
    ) {
        return quizService.submit(id, studentId, request);
    }

    @GetMapping("/{id}/results")
    public List<QuizSubmissionResponse> findResults(@PathVariable Long id) {
        return quizService.findSubmissionsByQuiz(id);
    }
}
