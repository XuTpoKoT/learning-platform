package com.example.learningplatform.service;

import com.example.learningplatform.domain.AnswerOption;
import com.example.learningplatform.domain.Course;
import com.example.learningplatform.domain.Module;
import com.example.learningplatform.domain.Question;
import com.example.learningplatform.domain.Quiz;
import com.example.learningplatform.domain.QuizAnswer;
import com.example.learningplatform.domain.QuizSubmission;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.NotificationType;
import com.example.learningplatform.domain.enums.Role;
import com.example.learningplatform.api.model.AnswerOptionRequest;
import com.example.learningplatform.api.model.QuestionCreateRequest;
import com.example.learningplatform.api.model.QuestionResponse;
import com.example.learningplatform.api.model.QuestionUpdateRequest;
import com.example.learningplatform.api.model.QuizCreateRequest;
import com.example.learningplatform.api.model.QuizResponse;
import com.example.learningplatform.api.model.QuizSubmitRequest;
import com.example.learningplatform.api.model.QuizSubmissionResponse;
import com.example.learningplatform.api.model.QuizUpdateRequest;
import com.example.learningplatform.exception.BadRequestException;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.CourseRepository;
import com.example.learningplatform.repository.EnrollmentRepository;
import com.example.learningplatform.repository.ModuleRepository;
import com.example.learningplatform.repository.QuestionRepository;
import com.example.learningplatform.repository.QuizRepository;
import com.example.learningplatform.repository.QuizSubmissionRepository;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;
    private final DtoMapper mapper;

    @Transactional
    public QuizResponse createForModule(Long moduleId, QuizCreateRequest request) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module with id " + moduleId + " not found"));
        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(request.title());
        quiz.setTimeLimit(request.timeLimit());
        module.getQuizzes().add(quiz);
        return mapper.toQuizResponse(quizRepository.save(quiz));
    }

    @Transactional
    public QuizResponse createForCourse(Long courseId, QuizCreateRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course with id " + courseId + " not found"));
        Quiz quiz = new Quiz();
        quiz.setCourse(course);
        quiz.setTitle(request.title());
        quiz.setTimeLimit(request.timeLimit());
        course.getQuizzes().add(quiz);
        return mapper.toQuizResponse(quizRepository.save(quiz));
    }

    @Transactional
    public QuizResponse update(Long id, QuizUpdateRequest request) {
        Quiz quiz = getQuiz(id);
        quiz.setTitle(request.title());
        quiz.setTimeLimit(request.timeLimit());
        if (request.courseId() != null) {
            Course course = courseRepository.findById(request.courseId())
                    .orElseThrow(() -> new NotFoundException("Course with id " + request.courseId() + " not found"));
            Module oldModule = quiz.getModule();
            Course oldCourse = quiz.getCourse();
            if (oldModule != null) {
                oldModule.getQuizzes().remove(quiz);
            }
            if (oldCourse != null && !oldCourse.getId().equals(course.getId())) {
                oldCourse.getQuizzes().remove(quiz);
            }
            quiz.setModule(null);
            quiz.setCourse(course);
            if (!course.getQuizzes().contains(quiz)) {
                course.getQuizzes().add(quiz);
            }
        }
        return mapper.toQuizResponse(quiz);
    }

    @Transactional(readOnly = true)
    public QuizResponse findById(Long id) {
        return mapper.toQuizResponse(getQuiz(id));
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> findByModule(Long moduleId) {
        return quizRepository.findByModuleId(moduleId).stream()
                .map(mapper::toQuizResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> findByCourse(Long courseId) {
        return quizRepository.findByCourseId(courseId).stream()
                .map(mapper::toQuizResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        quizRepository.delete(getQuiz(id));
    }

    @Transactional
    public QuestionResponse addQuestion(Long quizId, QuestionCreateRequest request) {
        Quiz quiz = getQuiz(quizId);
        Question question = new Question();
        question.setQuiz(quiz);
        applyQuestion(question, request.text(), request.type(), request.points(), request.orderIndex(), request.options());
        quiz.getQuestions().add(question);
        return mapper.toQuestionResponse(questionRepository.save(question));
    }

    @Transactional
    public QuestionResponse updateQuestion(Long questionId, QuestionUpdateRequest request) {
        Question question = getQuestion(questionId);
        applyQuestion(question, request.text(), request.type(), request.points(), request.orderIndex(), request.options());
        return mapper.toQuestionResponse(question);
    }

    @Transactional(readOnly = true)
    public QuestionResponse findQuestion(Long questionId) {
        return mapper.toQuestionResponse(getQuestion(questionId));
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> findQuestions(Long quizId) {
        return questionRepository.findByQuizIdOrderByOrderIndexAsc(quizId).stream()
                .map(mapper::toQuestionResponse)
                .toList();
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        questionRepository.delete(getQuestion(questionId));
    }

    @Transactional
    public QuizSubmissionResponse submit(Long quizId, Long studentId, QuizSubmitRequest request) {
        Quiz quiz = getQuiz(quizId);
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student with id " + studentId + " not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException("Only students can take quizzes");
        }
        Long courseId = quiz.getCourse() != null
                ? quiz.getCourse().getId()
                : quiz.getModule().getCourse().getId();
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new BadRequestException("Student is not enrolled in the course");
        }

        Map<Long, List<Long>> answers = new LinkedHashMap<>();
        try {
            request.answers().forEach((questionId, selectedIds) -> answers.put(Long.valueOf(questionId), selectedIds));
        } catch (NumberFormatException exception) {
            throw new BadRequestException("Question id must be a number");
        }

        Map<Long, Question> questionsById = quiz.getQuestions().stream()
                .collect(Collectors.toMap(Question::getId, question -> question, (first, second) -> first, LinkedHashMap::new));
        Set<Long> unknownQuestions = new HashSet<>(answers.keySet());
        unknownQuestions.removeAll(questionsById.keySet());
        if (!unknownQuestions.isEmpty()) {
            throw new BadRequestException("Unknown question ids: " + unknownQuestions);
        }

        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(0);
        submission.setMaxScore(0);

        int totalScore = 0;
        int maxScore = 0;

        for (Question question : quiz.getQuestions()) {
            List<Long> selectedIds = answers.getOrDefault(question.getId(), List.of());
            Map<Long, AnswerOption> optionsById = question.getOptions().stream()
                    .collect(Collectors.toMap(AnswerOption::getId, option -> option));
            for (Long selectedId : selectedIds) {
                if (!optionsById.containsKey(selectedId)) {
                    throw new BadRequestException(
                            "Option " + selectedId + " does not belong to question " + question.getId()
                    );
                }
            }

            Set<Long> correctIds = question.getOptions().stream()
                    .filter(AnswerOption::isCorrect)
                    .map(AnswerOption::getId)
                    .collect(Collectors.toSet());
            boolean questionCorrect = !selectedIds.isEmpty()
                    && new HashSet<>(selectedIds).equals(correctIds);

            maxScore += question.getPoints();
            if (questionCorrect) {
                totalScore += question.getPoints();
            }

            if (selectedIds.isEmpty()) {
                QuizAnswer answer = new QuizAnswer();
                answer.setQuizSubmission(submission);
                answer.setQuestion(question);
                answer.setCorrect(false);
                submission.getAnswers().add(answer);
            } else {
                for (Long selectedId : selectedIds) {
                    AnswerOption option = optionsById.get(selectedId);
                    QuizAnswer answer = new QuizAnswer();
                    answer.setQuizSubmission(submission);
                    answer.setQuestion(question);
                    answer.setSelectedOption(option);
                    answer.setCorrect(option.isCorrect());
                    submission.getAnswers().add(answer);
                }
            }
        }

        submission.setScore(totalScore);
        submission.setMaxScore(maxScore);
        QuizSubmission saved = quizSubmissionRepository.save(submission);
        notificationService.notify(
                student,
                "Тест пройден",
                "Тест \"" + quiz.getTitle() + "\": " + totalScore + " из " + maxScore,
                NotificationType.QUIZ
        );
        return mapper.toQuizSubmissionResponse(saved);
    }

    @Transactional(readOnly = true)
    public QuizSubmissionResponse findSubmission(Long id) {
        QuizSubmission submission = quizSubmissionRepository.findWithAnswersById(id)
                .orElseThrow(() -> new NotFoundException("Quiz submission with id " + id + " not found"));
        return mapper.toQuizSubmissionResponse(submission);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmissionResponse> findSubmissionsByQuiz(Long quizId) {
        return quizSubmissionRepository.findByQuizId(quizId).stream()
                .map(mapper::toQuizSubmissionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizSubmissionResponse> findSubmissionsByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId).stream()
                .map(mapper::toQuizSubmissionResponse)
                .toList();
    }

    private void applyQuestion(
            Question question,
            String text,
            com.example.learningplatform.domain.enums.QuestionType type,
            Integer points,
            Integer orderIndex,
            List<AnswerOptionRequest> optionRequests
    ) {
        question.setText(text);
        question.setType(type);
        question.setPoints(points);
        question.setOrderIndex(orderIndex);
        question.getOptions().clear();
        int index = 1;
        for (AnswerOptionRequest optionRequest : optionRequests) {
            AnswerOption option = new AnswerOption();
            option.setQuestion(question);
            option.setText(optionRequest.text());
            option.setCorrect(optionRequest.correct());
            option.setOrderIndex(optionRequest.orderIndex() != null ? optionRequest.orderIndex() : index);
            question.getOptions().add(option);
            index++;
        }
    }

    private Quiz getQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Quiz with id " + id + " not found"));
    }

    private Question getQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Question with id " + id + " not found"));
    }
}
