package trueLessons.TrueLessons.modules.quiz;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.answeroption.AnswerOption;
import trueLessons.TrueLessons.modules.answeroption.AnswerOptionRepository;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.module.ModuleRepository;
import trueLessons.TrueLessons.modules.question.Question;
import trueLessons.TrueLessons.modules.question.QuestionRepository;
import trueLessons.TrueLessons.modules.quiz.dto.QuizRequest;
import trueLessons.TrueLessons.modules.quiz.dto.QuizResponse;
import trueLessons.TrueLessons.modules.quizsubmission.QuizSubmission;
import trueLessons.TrueLessons.modules.quizsubmission.QuizSubmissionRepository;
import trueLessons.TrueLessons.modules.quizsubmission.dto.QuizSubmissionRequest;
import trueLessons.TrueLessons.modules.quizsubmission.dto.QuizSubmissionResponse;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class QuizService {

  private final QuizRepository quizRepository;
  private final ModuleRepository moduleRepository;
  private final QuestionRepository questionRepository;
  private final AnswerOptionRepository answerOptionRepository;
  private final QuizSubmissionRepository quizSubmissionRepository;
  private final UserRepository userRepository;

  public QuizService(QuizRepository quizRepository,
                     ModuleRepository moduleRepository,
                     QuestionRepository questionRepository,
                     AnswerOptionRepository answerOptionRepository,
                     QuizSubmissionRepository quizSubmissionRepository,
                     UserRepository userRepository) {
    this.quizRepository = quizRepository;
    this.moduleRepository = moduleRepository;
    this.questionRepository = questionRepository;
    this.answerOptionRepository = answerOptionRepository;
    this.quizSubmissionRepository = quizSubmissionRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public QuizResponse create(QuizRequest req) {
    Module module = moduleRepository.findById(req.moduleId())
            .orElseThrow(() -> new NotFoundException("Module", req.moduleId()));

    if (quizRepository.findByModuleId(req.moduleId()).isPresent()) {
      throw new trueLessons.TrueLessons.common.exception.ConflictException(
              "Module " + req.moduleId() + " already has a quiz");
    }

    Quiz quiz = Quiz.builder()
            .module(module)
            .title(req.title())
            .timeLimit(req.timeLimit())
            .build();

    return toResponse(quizRepository.save(quiz));
  }

  public QuizResponse findById(Long id) {
    Quiz q = quizRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Quiz", id));
    return toResponse(q);
  }

  public QuizResponse findWithQuestions(Long id) {
    Quiz q = quizRepository.findWithQuestionsById(id)
            .orElseThrow(() -> new NotFoundException("Quiz", id));
    quizRepository.findQuestionsWithOptionsByQuizId(id);
    return toResponse(q);
  }

  @Transactional
  public void delete(Long id) {
    Quiz q = quizRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Quiz", id));
    quizRepository.delete(q);
  }

  @Transactional
  public QuizSubmissionResponse take(QuizSubmissionRequest req) {
    User student = userRepository.findById(req.studentId())
            .orElseThrow(() -> new NotFoundException("User", req.studentId()));
    if (student.getRole() != User.Role.STUDENT) {
      throw new ValidationException("User " + req.studentId() + " is not a STUDENT");
    }

    Quiz quiz = quizRepository.findWithQuestionsById(req.quizId())
            .orElseThrow(() -> new NotFoundException("Quiz", req.quizId()));
    quizRepository.findQuestionsWithOptionsByQuizId(req.quizId());

    if (quiz.getQuestions() == null || quiz.getQuestions().isEmpty()) {
      throw new ValidationException("Quiz " + req.quizId() + " has no questions");
    }

    int totalQuestions = quiz.getQuestions().size();
    int correct = 0;

    Map<String, Long> answers = req.answers();
    for (Question question : quiz.getQuestions()) {
      Long selectedOptionId = answers.get(String.valueOf(question.getId()));
      if (selectedOptionId == null) {
        continue;
      }

      boolean optionBelongsToQuestion = question.getOptions().stream()
              .anyMatch(o -> o.getId().equals(selectedOptionId));
      if (!optionBelongsToQuestion) {
        throw new ValidationException(
                "Answer option " + selectedOptionId + " does not belong to question " + question.getId());
      }

      AnswerOption selected = question.getOptions().stream()
              .filter(o -> o.getId().equals(selectedOptionId))
              .findFirst()
              .orElse(null);

      if (selected != null && Boolean.TRUE.equals(selected.getIsCorrect())) {
        correct++;
      }
    }

    int scorePercent = (int) Math.round(correct * 100.0 / totalQuestions);

    QuizSubmission submission = QuizSubmission.builder()
            .quiz(quiz)
            .student(student)
            .score(scorePercent)
            .takenAt(LocalDateTime.now())
            .build();

    return toSubmissionResponse(quizSubmissionRepository.save(submission));
  }

  public List<QuizSubmissionResponse> findSubmissionsByQuiz(Long quizId) {
    if (!quizRepository.existsById(quizId)) {
      throw new NotFoundException("Quiz", quizId);
    }
    return quizSubmissionRepository.findByQuizWithStudents(quizId).stream()
            .map(this::toSubmissionResponse)
            .collect(Collectors.toList());
  }

  public List<QuizSubmissionResponse> findSubmissionsByStudent(Long studentId) {
    if (!userRepository.existsById(studentId)) {
      throw new NotFoundException("User", studentId);
    }
    return quizSubmissionRepository.findByStudentId(studentId).stream()
            .map(this::toSubmissionResponse)
            .collect(Collectors.toList());
  }

  private QuizResponse toResponse(Quiz q) {
    return new QuizResponse(
            q.getId(),
            q.getModule() != null ? q.getModule().getId() : null,
            q.getTitle(),
            q.getTimeLimit()
    );
  }

  private QuizSubmissionResponse toSubmissionResponse(QuizSubmission qs) {
    return new QuizSubmissionResponse(
            qs.getId(),
            qs.getQuiz() != null ? qs.getQuiz().getId() : null,
            qs.getStudent() != null ? qs.getStudent().getId() : null,
            qs.getStudent() != null ? qs.getStudent().getName() : null,
            qs.getScore(),
            qs.getTakenAt()
    );
  }
}