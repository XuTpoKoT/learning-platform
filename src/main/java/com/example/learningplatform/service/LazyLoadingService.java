package com.example.learningplatform.service;

import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LazyLoadingService {

    private final CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public List<String> moduleTitlesInsideTransaction(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course with id " + courseId + " not found"));
        return course.getModules().stream()
                .map(Module::getTitle)
                .toList();
    }

    public List<String> moduleTitlesOutsideTransaction(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course with id " + courseId + " not found"));
        return course.getModules().stream()
                .map(Module::getTitle)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> moduleTitlesWithEntityGraph(Long courseId) {
        Course course = courseRepository.findWithModulesAndTagsById(courseId)
                .orElseThrow(() -> new NotFoundException("Course with id " + courseId + " not found"));
        return course.getModules().stream()
                .map(Module::getTitle)
                .toList();
    }
}
