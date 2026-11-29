package com.example.learningplatform.web;

import com.example.learningplatform.api.model.EnrollmentCreateRequest;
import com.example.learningplatform.api.model.EnrollmentResponse;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @GetMapping("/{id}")
    public EnrollmentResponse findById(@PathVariable Long id) {
        return enrollmentService.findById(id);
    }

    @GetMapping
    public List<EnrollmentResponse> findAll(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId
    ) {
        if (studentId != null) {
            return enrollmentService.findByStudent(studentId);
        }
        if (courseId != null) {
            return enrollmentService.findByCourse(courseId);
        }
        throw new BadRequestException("Either studentId or courseId must be provided");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@Valid @RequestBody EnrollmentCreateRequest request) {
        return enrollmentService.enroll(request);
    }

    @PatchMapping("/{id}/complete")
    public EnrollmentResponse complete(@PathVariable Long id) {
        return enrollmentService.complete(id);
    }

    @PatchMapping("/{id}/cancel")
    public EnrollmentResponse cancel(@PathVariable Long id) {
        return enrollmentService.cancel(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        enrollmentService.delete(id);
    }
}
