package trueLessons.TrueLessons.modules.question;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.question.dto.QuestionRequest;
import trueLessons.TrueLessons.modules.question.dto.QuestionResponse;
import trueLessons.TrueLessons.modules.quiz.Quiz;
import trueLessons.TrueLessons.modules.quiz.QuizRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class QuestionService {

  private final QuestionRepository questionRepository;
  private final QuizRepository quizRepository;

  public QuestionService(QuestionRepository questionRepository, QuizRepository quizRepository) {
    this.questionRepository = questionRepository;
    this.quizRepository = quizRepository;
  }

  @Transactional
  public QuestionResponse create(QuestionRequest req) {
    Quiz quiz = quizRepository.findById(req.quizId())
            .orElseThrow(() -> new NotFoundException("Quiz", req.quizId()));

    Question question = Question.builder()
            .quiz(quiz)
            .text(req.text())
            .type(req.type())
            .build();

    return toResponse(questionRepository.save(question));
  }

  public QuestionResponse findById(Long id) {
    return toResponse(questionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Question", id)));
  }

  public List<QuestionResponse> findByQuiz(Long quizId) {
    if (!quizRepository.existsById(quizId)) {
      throw new NotFoundException("Quiz", quizId);
    }
    return questionRepository.findByQuizId(quizId).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public QuestionResponse update(Long id, QuestionRequest req) {
    Question q = questionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Question", id));
    q.setText(req.text());
    q.setType(req.type());
    return toResponse(questionRepository.save(q));
  }

  @Transactional
  public void delete(Long id) {
    Question q = questionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Question", id));
    questionRepository.delete(q);
  }

  private QuestionResponse toResponse(Question q) {
    return new QuestionResponse(
            q.getId(),
            q.getQuiz() != null ? q.getQuiz().getId() : null,
            q.getText(),
            q.getType() != null ? q.getType().name() : null
    );
  }
}