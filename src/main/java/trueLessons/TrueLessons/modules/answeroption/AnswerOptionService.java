package trueLessons.TrueLessons.modules.answeroption;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.answeroption.dto.AnswerOptionRequest;
import trueLessons.TrueLessons.modules.answeroption.dto.AnswerOptionResponse;
import trueLessons.TrueLessons.modules.question.Question;
import trueLessons.TrueLessons.modules.question.QuestionRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnswerOptionService {

  private final AnswerOptionRepository answerOptionRepository;
  private final QuestionRepository questionRepository;

  public AnswerOptionService(AnswerOptionRepository answerOptionRepository,
                             QuestionRepository questionRepository) {
    this.answerOptionRepository = answerOptionRepository;
    this.questionRepository = questionRepository;
  }

  @Transactional
  public AnswerOptionResponse create(AnswerOptionRequest req) {
    Question question = questionRepository.findById(req.questionId())
            .orElseThrow(() -> new NotFoundException("Question", req.questionId()));

    AnswerOption option = AnswerOption.builder()
            .question(question)
            .text(req.text())
            .isCorrect(req.isCorrect())
            .build();

    return toResponse(answerOptionRepository.save(option));
  }

  public AnswerOptionResponse findById(Long id) {
    return toResponse(answerOptionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("AnswerOption", id)));
  }

  public List<AnswerOptionResponse> findByQuestion(Long questionId) {
    if (!questionRepository.existsById(questionId)) {
      throw new NotFoundException("Question", questionId);
    }
    return answerOptionRepository.findByQuestionId(questionId).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public AnswerOptionResponse update(Long id, AnswerOptionRequest req) {
    AnswerOption o = answerOptionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("AnswerOption", id));
    o.setText(req.text());
    o.setIsCorrect(req.isCorrect());
    return toResponse(answerOptionRepository.save(o));
  }

  @Transactional
  public void delete(Long id) {
    AnswerOption o = answerOptionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("AnswerOption", id));
    answerOptionRepository.delete(o);
  }

  private AnswerOptionResponse toResponse(AnswerOption o) {
    return new AnswerOptionResponse(
            o.getId(),
            o.getQuestion() != null ? o.getQuestion().getId() : null,
            o.getText(),
            o.getIsCorrect()
    );
  }
}