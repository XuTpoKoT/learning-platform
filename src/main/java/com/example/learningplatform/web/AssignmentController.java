package com.example.learningplatform.web;

import com.example.learningplatform.api.model.AssignmentRequest;
import com.example.learningplatform.api.model.AssignmentResponse;
import com.example.learningplatform.api.model.SubmissionCreateRequest;
import com.example.learningplatform.api.model.SubmissionResponse;
import com.example.learningplatform.service.AssignmentService;
import com.example.learningplatform.service.SubmissionService;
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
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;

    @GetMapping
    public List<AssignmentResponse> findByLesson(@RequestParam Long lessonId) {
        return assignmentService.findByLesson(lessonId);
    }

    @GetMapping("/{id}")
    public AssignmentResponse findById(@PathVariable Long id) {
        return assignmentService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public AssignmentResponse update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void delete(@PathVariable Long id) {
        assignmentService.delete(id);
    }

    @GetMapping("/{id}/submissions")
    public List<SubmissionResponse> findSubmissions(@PathVariable Long id) {
        return submissionService.findByAssignment(id);
    }

    @PostMapping("/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submit(
            @PathVariable Long id,
            @RequestParam Long studentId,
            @Valid @RequestBody SubmissionCreateRequest request
    ) {
        return submissionService.submit(id, studentId, request);
    }
}
