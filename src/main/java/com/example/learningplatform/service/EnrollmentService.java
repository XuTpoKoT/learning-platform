package com.example.learningplatform.service;

import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.Enrollment;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.EnrollmentStatus;
import com.example.learningplatform.domain.enums.NotificationType;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.api.model.EnrollmentCreateRequest;
import com.example.learningplatform.api.model.EnrollmentResponse;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.EnrollmentRepository;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final NotificationService notificationService;
    private final DtoMapper mapper;

    @Transactional
    public EnrollmentResponse enroll(EnrollmentCreateRequest request) {
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("Student with id " + request.studentId() + " not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException("Only users with role STUDENT can be enrolled");
        }
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new NotFoundException("Course with id " + request.courseId() + " not found"));
        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new ConflictException("Student is already enrolled in this course");
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        Enrollment saved = enrollmentRepository.save(enrollment);
        notificationService.notify(
                student,
                "Запись на курс",
                "Вы записаны на курс \"" + course.getTitle() + "\"",
                NotificationType.ENROLLMENT
        );
        return mapper.toEnrollmentResponse(saved);
    }

    @Transactional
    public EnrollmentResponse complete(Long id) {
        Enrollment enrollment = getEnrollment(id);
        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        enrollment.setCompletedAt(LocalDateTime.now());
        notificationService.notify(
                enrollment.getStudent(),
                "Курс завершён",
                "Курс \"" + enrollment.getCourse().getTitle() + "\" отмечен как завершённый",
                NotificationType.ENROLLMENT
        );
        return mapper.toEnrollmentResponse(enrollment);
    }

    @Transactional
    public EnrollmentResponse cancel(Long id) {
        Enrollment enrollment = getEnrollment(id);
        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        return mapper.toEnrollmentResponse(enrollment);
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse findById(Long id) {
        return mapper.toEnrollmentResponse(getEnrollment(id));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(mapper::toEnrollmentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId).stream()
                .map(mapper::toEnrollmentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isEnrolled(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    @Transactional
    public void delete(Long id) {
        enrollmentRepository.delete(getEnrollment(id));
    }

    private Enrollment getEnrollment(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Enrollment with id " + id + " not found"));
    }
}
