package com.example.learningplatform.service;

import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.CourseReview;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.api.model.ReviewCreateRequest;
import com.example.learningplatform.api.model.ReviewResponse;
import com.example.learningplatform.api.model.ReviewUpdateRequest;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.CourseReviewRepository;
import com.example.learningplatform.repository.EnrollmentRepository;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final CourseReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final DtoMapper mapper;

    @Transactional
    public ReviewResponse create(Long courseId, Long studentId, ReviewCreateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course with id " + courseId + " not found"));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student with id " + studentId + " not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException("Only students can leave course reviews");
        }
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new BadRequestException("Student is not enrolled in the course");
        }
        if (reviewRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw new ConflictException("Student has already reviewed this course");
        }
        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(student);
        review.setRating(request.rating());
        review.setComment(request.comment());
        return mapper.toReviewResponse(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponse update(Long reviewId, ReviewUpdateRequest request) {
        CourseReview review = getReview(reviewId);
        review.setRating(request.rating());
        review.setComment(request.comment());
        return mapper.toReviewResponse(review);
    }

    @Transactional(readOnly = true)
    public ReviewResponse findById(Long id) {
        return mapper.toReviewResponse(getReview(id));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findByCourse(Long courseId) {
        return reviewRepository.findByCourseId(courseId).stream()
                .map(mapper::toReviewResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findByStudent(Long studentId) {
        return reviewRepository.findByStudentId(studentId).stream()
                .map(mapper::toReviewResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        reviewRepository.delete(getReview(id));
    }

    private CourseReview getReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course review with id " + id + " not found"));
    }
}
