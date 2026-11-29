package com.example.learningplatform.web;

import com.example.learningplatform.api.model.ReviewCreateRequest;
import com.example.learningplatform.api.model.ReviewResponse;
import com.example.learningplatform.api.model.ReviewUpdateRequest;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/{id}")
    public ReviewResponse findById(@PathVariable Long id) {
        return reviewService.findById(id);
    }

    @GetMapping
    public List<ReviewResponse> findAll(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId
    ) {
        if (courseId != null) {
            return reviewService.findByCourse(courseId);
        }
        if (studentId != null) {
            return reviewService.findByStudent(studentId);
        }
        throw new BadRequestException("Either courseId or studentId must be provided");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(
            @RequestParam Long courseId,
            @RequestParam Long studentId,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        return reviewService.create(courseId, studentId, request);
    }

    @PutMapping("/{id}")
    public ReviewResponse update(@PathVariable Long id, @Valid @RequestBody ReviewUpdateRequest request) {
        return reviewService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        reviewService.delete(id);
    }
}
