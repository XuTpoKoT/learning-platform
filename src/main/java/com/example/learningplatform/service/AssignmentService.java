package com.example.learningplatform.service;

import com.example.learningplatform.domain.Assignment;
import com.example.learningplatform.domain.Lesson;
import com.example.learningplatform.api.model.AssignmentRequest;
import com.example.learningplatform.api.model.AssignmentResponse;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.AssignmentRepository;
import com.example.learningplatform.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final DtoMapper mapper;

    @Transactional
    public AssignmentResponse create(Long lessonId, AssignmentRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new NotFoundException("Lesson with id " + lessonId + " not found"));
        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore());
        lesson.getAssignments().add(assignment);
        return mapper.toAssignmentResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public AssignmentResponse update(Long id, AssignmentRequest request) {
        Assignment assignment = getAssignment(id);
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore());
        return mapper.toAssignmentResponse(assignment);
    }

    @Transactional(readOnly = true)
    public AssignmentResponse findById(Long id) {
        return mapper.toAssignmentResponse(getAssignment(id));
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> findByLesson(Long lessonId) {
        return assignmentRepository.findByLessonId(lessonId).stream()
                .map(mapper::toAssignmentResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        assignmentRepository.delete(getAssignment(id));
    }

    private Assignment getAssignment(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignment with id " + id + " not found"));
    }
}
