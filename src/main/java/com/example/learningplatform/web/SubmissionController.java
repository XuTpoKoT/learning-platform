package com.example.learningplatform.web;

import com.example.learningplatform.api.model.SubmissionGradeRequest;
import com.example.learningplatform.api.model.SubmissionResponse;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @GetMapping("/{id}")
    public SubmissionResponse findById(@PathVariable Long id) {
        return submissionService.findById(id);
    }

    @GetMapping
    public List<SubmissionResponse> findAll(
            @RequestParam(required = false) Long assignmentId,
            @RequestParam(required = false) Long studentId
    ) {
        if (assignmentId != null) {
            return submissionService.findByAssignment(assignmentId);
        }
        if (studentId != null) {
            return submissionService.findByStudent(studentId);
        }
        throw new BadRequestException("Either assignmentId or studentId must be provided");
    }

    @PostMapping("/{id}/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public SubmissionResponse grade(
            @PathVariable Long id,
            @Valid @RequestBody SubmissionGradeRequest request
    ) {
        return submissionService.grade(id, request);
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public SubmissionResponse returnForRevision(
            @PathVariable Long id,
            @RequestParam(required = false) String feedback
    ) {
        return submissionService.returnForRevision(id, feedback);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        submissionService.delete(id);
    }
}
