package com.example.learningplatform.mapper;

import com.example.learningplatform.domain.AnswerOption;
import com.example.learningplatform.domain.Assignment;
import com.example.learningplatform.domain.Category;
import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.CourseReview;
import com.example.learningplatform.domain.Enrollment;
import com.example.learningplatform.domain.Lesson;
import com.example.learningplatform.domain.LessonMaterial;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.domain.Notification;
import com.example.learningplatform.domain.Profile;
import com.example.learningplatform.domain.Question;
import com.example.learningplatform.domain.Quiz;
import com.example.learningplatform.domain.QuizAnswer;
import com.example.learningplatform.domain.QuizSubmission;
import com.example.learningplatform.domain.Submission;
import com.example.learningplatform.domain.Tag;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.api.model.AssignmentResponse;
import com.example.learningplatform.api.model.LessonMaterialResponse;
import com.example.learningplatform.api.model.LessonResponse;
import com.example.learningplatform.api.model.ModuleResponse;
import com.example.learningplatform.api.model.CategoryResponse;
import com.example.learningplatform.api.model.CourseResponse;
import com.example.learningplatform.api.model.TagResponse;
import com.example.learningplatform.api.model.EnrollmentResponse;
import com.example.learningplatform.api.model.ReviewResponse;
import com.example.learningplatform.api.model.SubmissionResponse;
import com.example.learningplatform.api.model.NotificationResponse;
import com.example.learningplatform.api.model.AnswerOptionResponse;
import com.example.learningplatform.api.model.QuestionResponse;
import com.example.learningplatform.api.model.QuizAnswerResponse;
import com.example.learningplatform.api.model.QuizResponse;
import com.example.learningplatform.api.model.QuizSubmissionResponse;
import com.example.learningplatform.api.model.ProfileResponse;
import com.example.learningplatform.api.model.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface DtoMapper {

    @Mapping(target = "userId", source = "user.id")
    ProfileResponse toProfileResponse(Profile profile);

    UserResponse toUserResponse(User user);

    CategoryResponse toCategoryResponse(Category category);

    TagResponse toTagResponse(Tag tag);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.name")
    CourseResponse toCourseResponse(Course course);

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    ModuleResponse toModuleResponse(Module module);

    @Mapping(target = "moduleId", source = "module.id")
    @Mapping(target = "moduleTitle", source = "module.title")
    LessonResponse toLessonResponse(Lesson lesson);

    @Mapping(target = "lessonId", source = "lesson.id")
    LessonMaterialResponse toLessonMaterialResponse(LessonMaterial material);

    @Mapping(target = "lessonId", source = "lesson.id")
    @Mapping(target = "lessonTitle", source = "lesson.title")
    AssignmentResponse toAssignmentResponse(Assignment assignment);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    EnrollmentResponse toEnrollmentResponse(Enrollment enrollment);

    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "assignmentTitle", source = "assignment.title")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    SubmissionResponse toSubmissionResponse(Submission submission);

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    ReviewResponse toReviewResponse(CourseReview review);

    @Mapping(target = "moduleId", source = "module.id")
    @Mapping(target = "moduleTitle", source = "module.title")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseTitle", source = "course.title")
    QuizResponse toQuizResponse(Quiz quiz);

    @Mapping(target = "quizId", source = "quiz.id")
    QuestionResponse toQuestionResponse(Question question);

    @Mapping(target = "questionId", source = "question.id")
    AnswerOptionResponse toAnswerOptionResponse(AnswerOption option);

    @Mapping(target = "quizId", source = "quiz.id")
    @Mapping(target = "quizTitle", source = "quiz.title")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.name")
    QuizSubmissionResponse toQuizSubmissionResponse(QuizSubmission submission);

    @Mapping(target = "questionId", source = "question.id")
    @Mapping(target = "questionText", source = "question.text")
    @Mapping(target = "selectedOptionId", source = "selectedOption.id")
    @Mapping(target = "selectedOptionText", source = "selectedOption.text")
    QuizAnswerResponse toQuizAnswerResponse(QuizAnswer answer);

    @Mapping(target = "recipientId", source = "recipient.id")
    NotificationResponse toNotificationResponse(Notification notification);
}
