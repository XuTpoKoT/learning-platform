package com.example.learningplatform.web;

import com.example.learningplatform.api.model.LessonCreateRequest;
import com.example.learningplatform.api.model.LessonResponse;
import com.example.learningplatform.api.model.ModuleResponse;
import com.example.learningplatform.api.model.ModuleUpdateRequest;
import com.example.learningplatform.api.model.QuizCreateRequest;
import com.example.learningplatform.api.model.QuizResponse;
import com.example.learningplatform.service.LessonService;
import com.example.learningplatform.service.ModuleService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;
    private final LessonService lessonService;
    private final QuizService quizService;

    @GetMapping("/{id}")
    public ModuleResponse findById(@PathVariable Long id) {
        return moduleService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ModuleResponse update(@PathVariable Long id, @Valid @RequestBody ModuleUpdateRequest request) {
        return moduleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void delete(@PathVariable Long id) {
        moduleService.delete(id);
    }

    @GetMapping("/{id}/lessons")
    public List<LessonResponse> findLessons(@PathVariable Long id) {
        return lessonService.findByModule(id);
    }

    @PostMapping("/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public LessonResponse addLesson(@PathVariable Long id, @Valid @RequestBody LessonCreateRequest request) {
        return lessonService.create(id, request);
    }

    @GetMapping("/{id}/quizzes")
    public List<QuizResponse> findQuizzes(@PathVariable Long id) {
        return quizService.findByModule(id);
    }

    @PostMapping("/{id}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public QuizResponse addQuiz(@PathVariable Long id, @Valid @RequestBody QuizCreateRequest request) {
        return quizService.createForModule(id, request);
    }
}
