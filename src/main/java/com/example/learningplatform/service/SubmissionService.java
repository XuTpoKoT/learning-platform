package com.example.learningplatform.service;

import com.example.learningplatform.domain.Assignment;
import com.example.learningplatform.domain.Submission;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.NotificationType;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.domain.enums.SubmissionStatus;
import com.example.learningplatform.api.model.SubmissionCreateRequest;
import com.example.learningplatform.api.model.SubmissionGradeRequest;
import com.example.learningplatform.api.model.SubmissionResponse;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.AssignmentRepository;
import com.example.learningplatform.repository.EnrollmentRepository;
import com.example.learningplatform.repository.SubmissionRepository;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;
    private final DtoMapper mapper;

    @Transactional
    public SubmissionResponse submit(Long assignmentId, Long studentId, SubmissionCreateRequest request) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student with id " + studentId + " not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException("Only students can submit assignments");
        }
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment with id " + assignmentId + " not found"));
        Long courseId = assignment.getLesson().getModule().getCourse().getId();
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new BadRequestException("Student is not enrolled in the course");
        }
        if (submissionRepository.existsByAssignmentIdAndStudentId(assignmentId, studentId)) {
            throw new ConflictException("Student has already submitted this assignment");
        }
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(request.content());
        submission.setStatus(SubmissionStatus.SUBMITTED);
        Submission saved = submissionRepository.save(submission);
        notificationService.notify(
                student,
                "Задание отправлено",
                "Решение по заданию \"" + assignment.getTitle() + "\" принято",
                NotificationType.ASSIGNMENT
        );
        return mapper.toSubmissionResponse(saved);
    }

    @Transactional
    public SubmissionResponse grade(Long submissionId, SubmissionGradeRequest request) {
        Submission submission = getSubmission(submissionId);
        if (request.score() > submission.getAssignment().getMaxScore()) {
            throw new BadRequestException("Score cannot be greater than max score");
        }
        submission.setScore(request.score());
        submission.setFeedback(request.feedback());
        submission.setStatus(SubmissionStatus.GRADED);
        notificationService.notify(
                submission.getStudent(),
                "Задание проверено",
                "Задание \"" + submission.getAssignment().getTitle() + "\" оценено: " + request.score(),
                NotificationType.ASSIGNMENT
        );
        return mapper.toSubmissionResponse(submission);
    }

    @Transactional
    public SubmissionResponse returnForRevision(Long submissionId, String feedback) {
        Submission submission = getSubmission(submissionId);
        submission.setFeedback(feedback);
        submission.setStatus(SubmissionStatus.RETURNED);
        return mapper.toSubmissionResponse(submission);
    }

    @Transactional(readOnly = true)
    public SubmissionResponse findById(Long id) {
        return mapper.toSubmissionResponse(getSubmission(id));
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> findByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId).stream()
                .map(mapper::toSubmissionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> findByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId).stream()
                .map(mapper::toSubmissionResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        submissionRepository.delete(getSubmission(id));
    }

    private Submission getSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Submission with id " + id + " not found"));
    }
}
