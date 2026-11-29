package com.example.learningplatform;

import com.example.learningplatform.domain.enums.QuestionType;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.api.model.AssignmentRequest;
import com.example.learningplatform.api.model.AssignmentResponse;
import com.example.learningplatform.api.model.LessonCreateRequest;
import com.example.learningplatform.api.model.LessonResponse;
import com.example.learningplatform.api.model.ModuleCreateRequest;
import com.example.learningplatform.api.model.ModuleResponse;
import com.example.learningplatform.api.model.CategoryRequest;
import com.example.learningplatform.api.model.CategoryResponse;
import com.example.learningplatform.api.model.CourseCreateRequest;
import com.example.learningplatform.api.model.CourseResponse;
import com.example.learningplatform.api.model.EnrollmentCreateRequest;
import com.example.learningplatform.api.model.EnrollmentResponse;
import com.example.learningplatform.api.model.ReviewCreateRequest;
import com.example.learningplatform.api.model.ReviewResponse;
import com.example.learningplatform.api.model.SubmissionCreateRequest;
import com.example.learningplatform.api.model.SubmissionGradeRequest;
import com.example.learningplatform.api.model.SubmissionResponse;
import com.example.learningplatform.api.model.AnswerOptionRequest;
import com.example.learningplatform.api.model.AnswerOptionResponse;
import com.example.learningplatform.api.model.QuestionCreateRequest;
import com.example.learningplatform.api.model.QuestionResponse;
import com.example.learningplatform.api.model.QuizCreateRequest;
import com.example.learningplatform.api.model.QuizResponse;
import com.example.learningplatform.api.model.QuizSubmitRequest;
import com.example.learningplatform.api.model.QuizSubmissionResponse;
import com.example.learningplatform.api.model.UserCreateRequest;
import com.example.learningplatform.api.model.UserResponse;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.exception.ConflictException;
import com.example.learningplatform.service.AssignmentService;
import com.example.learningplatform.service.CategoryService;
import com.example.learningplatform.service.CourseService;
import com.example.learningplatform.service.EnrollmentService;
import com.example.learningplatform.service.LessonService;
import com.example.learningplatform.service.ModuleService;
import com.example.learningplatform.service.NotificationService;
import com.example.learningplatform.service.QuizService;
import com.example.learningplatform.service.ReviewService;
import com.example.learningplatform.service.SubmissionService;
import com.example.learningplatform.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BusinessLogicIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private NotificationService notificationService;

    @Test
    void completesCourseEnrollmentAssignmentAndReviewFlow() {
        UserResponse teacher = teacher("flow-teacher@test.local");
        UserResponse student = student("flow-student@test.local");
        CategoryResponse category = categoryService.create(new CategoryRequest("Programming"));

        CourseResponse course = courseService.create(new CourseCreateRequest(
                "Spring Boot",
                "Backend course",
                "6 weeks",
                null,
                category.id(),
                teacher.id(),
                List.of("Java", "Spring")
        ));

        ModuleResponse module = moduleService.create(course.id(), new ModuleCreateRequest("Module", 1, null));
        LessonResponse lesson = lessonService.create(module.id(), new LessonCreateRequest(
                "Lesson",
                "Content",
                "https://example.com/video",
                1
        ));
        AssignmentResponse assignment = assignmentService.create(lesson.id(), new AssignmentRequest(
                "Homework",
                "Do it",
                LocalDateTime.now().plusDays(3),
                100
        ));

        EnrollmentResponse enrollment = enrollmentService.enroll(new EnrollmentCreateRequest(student.id(), course.id()));
        assertThat(enrollment.status().name()).isEqualTo("ACTIVE");

        assertThatThrownBy(() -> enrollmentService.enroll(new EnrollmentCreateRequest(student.id(), course.id())))
                .isInstanceOf(ConflictException.class);

        SubmissionResponse submission = submissionService.submit(
                assignment.id(),
                student.id(),
                new SubmissionCreateRequest("My solution")
        );
        assertThat(submission.status().name()).isEqualTo("SUBMITTED");
        assertThat(submission.score()).isNull();

        assertThatThrownBy(() -> submissionService.grade(
                submission.id(),
                new SubmissionGradeRequest(101, "Too much")
        )).isInstanceOf(BadRequestException.class);

        SubmissionResponse graded = submissionService.grade(
                submission.id(),
                new SubmissionGradeRequest(95, "Good job")
        );
        assertThat(graded.status().name()).isEqualTo("GRADED");
        assertThat(graded.score()).isEqualTo(95);
        assertThat(graded.feedback()).isEqualTo("Good job");

        ReviewResponse review = reviewService.create(
                course.id(),
                student.id(),
                new ReviewCreateRequest(5, "Great course")
        );
        assertThat(review.rating()).isEqualTo(5);

        assertThatThrownBy(() -> reviewService.create(
                course.id(),
                student.id(),
                new ReviewCreateRequest(4, "Second review")
        )).isInstanceOf(ConflictException.class);

        assertThat(notificationService.findByRecipient(student.id())).hasSizeGreaterThanOrEqualTo(3);
    }

    @Test
    void calculatesQuizScoreAndStoresAnswers() {
        UserResponse teacher = teacher("quiz-teacher@test.local");
        UserResponse student = student("quiz-student@test.local");
        CategoryResponse category = categoryService.create(new CategoryRequest("Programming"));
        CourseResponse course = courseService.create(new CourseCreateRequest(
                "Quiz course",
                null,
                null,
                null,
                category.id(),
                teacher.id(),
                List.of()
        ));
        ModuleResponse module = moduleService.create(course.id(), new ModuleCreateRequest("Module", 1, null));
        enrollmentService.enroll(new EnrollmentCreateRequest(student.id(), course.id()));

        QuizResponse quiz = quizService.createForModule(module.id(), new QuizCreateRequest("Quiz", 10, null));

        QuestionResponse single = quizService.addQuestion(quiz.id(), new QuestionCreateRequest(
                "2 + 2 = ?",
                QuestionType.SINGLE_CHOICE,
                10,
                1,
                List.of(
                        new AnswerOptionRequest("4", true, 1),
                        new AnswerOptionRequest("5", false, 2)
                )
        ));
        QuestionResponse multiple = quizService.addQuestion(quiz.id(), new QuestionCreateRequest(
                "Choose JPA fetch types",
                QuestionType.MULTIPLE_CHOICE,
                20,
                2,
                List.of(
                        new AnswerOptionRequest("LAZY", true, 1),
                        new AnswerOptionRequest("PROXY", false, 2),
                        new AnswerOptionRequest("EAGER", true, 3)
                )
        ));

        Long correctSingle = optionId(single, "4");
        Long wrongSingle = optionId(single, "5");
        Long lazy = optionId(multiple, "LAZY");
        Long eager = optionId(multiple, "EAGER");

        QuizSubmissionResponse result = quizService.submit(
                quiz.id(),
                student.id(),
                new QuizSubmitRequest(Map.of(
                        String.valueOf(single.id()), List.of(correctSingle),
                        String.valueOf(multiple.id()), List.of(lazy, eager)
                ))
        );

        assertThat(result.score()).isEqualTo(30);
        assertThat(result.maxScore()).isEqualTo(30);
        assertThat(result.answers()).hasSize(3);

        QuizSubmissionResponse failed = quizService.submit(
                quiz.id(),
                student.id(),
                new QuizSubmitRequest(Map.of(
                        String.valueOf(single.id()), List.of(wrongSingle),
                        String.valueOf(multiple.id()), List.of(lazy)
                ))
        );

        assertThat(failed.score()).isZero();
        assertThat(failed.maxScore()).isEqualTo(30);
        assertThat(quizService.findSubmissionsByQuiz(quiz.id())).hasSize(2);

        assertThatThrownBy(() -> quizService.submit(
                quiz.id(),
                student.id(),
                new QuizSubmitRequest(Map.of("9999", List.of(correctSingle)))
        )).isInstanceOf(BadRequestException.class);
    }

    private UserResponse teacher(String email) {
        return userService.create(new UserCreateRequest("Teacher", email, "secret123", Role.TEACHER, null));
    }

    private UserResponse student(String email) {
        return userService.create(new UserCreateRequest("Student", email, "secret123", Role.STUDENT, null));
    }

    private Long optionId(QuestionResponse question, String text) {
        return question.options().stream()
                .filter(option -> option.text().equals(text))
                .map(AnswerOptionResponse::id)
                .findFirst()
                .orElseThrow();
    }
}
