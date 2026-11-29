package com.example.learningplatform.web;

import com.example.learningplatform.api.model.AssignmentRequest;
import com.example.learningplatform.api.model.AssignmentResponse;
import com.example.learningplatform.api.model.LessonMaterialRequest;
import com.example.learningplatform.api.model.LessonMaterialResponse;
import com.example.learningplatform.api.model.LessonResponse;
import com.example.learningplatform.api.model.LessonUpdateRequest;
import com.example.learningplatform.service.AssignmentService;
import com.example.learningplatform.service.LessonService;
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
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;
    private final AssignmentService assignmentService;

    @GetMapping("/{id}")
    public LessonResponse findById(@PathVariable Long id) {
        return lessonService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public LessonResponse update(@PathVariable Long id, @Valid @RequestBody LessonUpdateRequest request) {
        return lessonService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void delete(@PathVariable Long id) {
        lessonService.delete(id);
    }

    @GetMapping("/{id}/materials")
    public List<LessonMaterialResponse> findMaterials(@PathVariable Long id) {
        return lessonService.findMaterials(id);
    }

    @PostMapping("/{id}/materials")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public LessonMaterialResponse addMaterial(
            @PathVariable Long id,
            @Valid @RequestBody LessonMaterialRequest request
    ) {
        return lessonService.addMaterial(id, request);
    }

    @DeleteMapping("/materials/{materialId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public void deleteMaterial(@PathVariable Long materialId) {
        lessonService.deleteMaterial(materialId);
    }

    @GetMapping("/{id}/assignments")
    public List<AssignmentResponse> findAssignments(@PathVariable Long id) {
        return assignmentService.findByLesson(id);
    }

    @PostMapping("/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public AssignmentResponse addAssignment(
            @PathVariable Long id,
            @Valid @RequestBody AssignmentRequest request
    ) {
        return assignmentService.create(id, request);
    }
}
