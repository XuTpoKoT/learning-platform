package com.example.learningplatform.service;

import com.example.learningplatform.domain.Category;
import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.api.model.CourseCreateRequest;
import com.example.learningplatform.api.model.CourseResponse;
import com.example.learningplatform.api.model.CourseUpdateRequest;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.CategoryRepository;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TagService tagService;
    private final DtoMapper mapper;

    @Transactional
    public CourseResponse create(CourseCreateRequest request) {
        Course course = new Course();
        apply(course, request.title(), request.description(), request.duration(), request.startDate(),
                request.categoryId(), request.teacherId(), request.tags());
        return mapper.toCourseResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseUpdateRequest request) {
        Course course = getCourse(id);
        apply(course, request.title(), request.description(), request.duration(), request.startDate(),
                request.categoryId(), request.teacherId(), request.tags());
        return mapper.toCourseResponse(course);
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        return mapper.toCourseResponse(getCourse(id));
    }

    @Transactional(readOnly = true)
    public Page<CourseResponse> findAll(Long categoryId, Long teacherId, String query, Pageable pageable) {
        Specification<Course> specification = (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (teacherId != null) {
                predicates.add(cb.equal(root.get("teacher").get("id"), teacherId));
            }
            if (query != null && !query.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + query.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return courseRepository.findAll(specification, pageable)
                .map(mapper::toCourseResponse);
    }

    @Transactional
    public void delete(Long id) {
        courseRepository.delete(getCourse(id));
    }

    private void apply(
            Course course,
            String title,
            String description,
            String duration,
            java.time.LocalDate startDate,
            Long categoryId,
            Long teacherId,
            List<String> tags
    ) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category with id " + categoryId + " not found"));
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new NotFoundException("Teacher with id " + teacherId + " not found"));
        if (teacher.getRole() == Role.STUDENT) {
            throw new BadRequestException("User " + teacherId + " is not a teacher");
        }
        course.setTitle(title);
        course.setDescription(description);
        course.setDuration(duration);
        course.setStartDate(startDate);
        course.setCategory(category);
        course.setTeacher(teacher);
        course.setTags(tagService.resolveTags(tags == null ? Set.of() : new LinkedHashSet<>(tags)));
    }

    private Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course with id " + id + " not found"));
    }
}
