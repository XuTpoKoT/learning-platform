package com.example.learningplatform.web;

import com.example.learningplatform.api.model.ModuleCreateRequest;
import com.example.learningplatform.api.model.ModuleResponse;
import com.example.learningplatform.api.model.CourseCreateRequest;
import com.example.learningplatform.api.model.CourseResponse;
import com.example.learningplatform.api.model.CourseUpdateRequest;
import com.example.learningplatform.api.model.PageCourseResponse;
import com.example.learningplatform.api.model.EnrollmentResponse;
import com.example.learningplatform.api.model.ReviewCreateRequest;
import com.example.learningplatform.api.model.ReviewResponse;
import com.example.learningplatform.service.CourseService;
import com.example.learningplatform.service.EnrollmentService;
import com.example.learningplatform.service.ModuleService;
import com.example.learningplatform.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final ModuleService moduleService;
    private final EnrollmentService enrollmentService;
    private final ReviewService reviewService;

    @GetMapping
    public PageCourseResponse findAll(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        Page<CourseResponse> page = courseService.findAll(categoryId, teacherId, q, pageable);
        return new PageCourseResponse(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.isFirst(),
                page.isLast(),
                page.isEmpty()
        );
    }

    @GetMapping("/{id}")
    public CourseResponse findById(@PathVariable Long id) {
        return courseService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public CourseResponse create(@Valid @RequestBody CourseCreateRequest request) {
        return courseService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseUpdateRequest request) {
        return courseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        courseService.delete(id);
    }

    @GetMapping("/{id}/modules")
    public List<ModuleResponse> findModules(@PathVariable Long id) {
        return moduleService.findByCourse(id);
    }

    @PostMapping("/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ModuleResponse addModule(@PathVariable Long id, @Valid @RequestBody ModuleCreateRequest request) {
        return moduleService.create(id, request);
    }

    @GetMapping("/{id}/enrollments")
    public List<EnrollmentResponse> findEnrollments(@PathVariable Long id) {
        return enrollmentService.findByCourse(id);
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> findReviews(@PathVariable Long id) {
        return reviewService.findByCourse(id);
    }

    @PostMapping("/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse addReview(
            @PathVariable Long id,
            @RequestParam Long studentId,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        return reviewService.create(id, studentId, request);
    }
}
