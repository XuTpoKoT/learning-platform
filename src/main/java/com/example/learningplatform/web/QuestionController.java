package com.example.learningplatform.web;

import com.example.learningplatform.api.model.QuestionResponse;
import com.example.learningplatform.api.model.QuestionUpdateRequest;
import com.example.learningplatform.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuizService quizService;

    @GetMapping("/{id}")
    public QuestionResponse findById(@PathVariable Long id) {
        return quizService.findQuestion(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public QuestionResponse update(@PathVariable Long id, @Valid @RequestBody QuestionUpdateRequest request) {
        return quizService.updateQuestion(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void delete(@PathVariable Long id) {
        quizService.deleteQuestion(id);
    }
}
