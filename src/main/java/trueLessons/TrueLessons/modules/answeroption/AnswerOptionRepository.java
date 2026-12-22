package trueLessons.TrueLessons.modules.answeroption;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
  List<AnswerOption> findByQuestionId(Long questionId);

  List<AnswerOption> findByQuestionIdAndIsCorrectTrue(Long questionId);
}