package trueLessons.TrueLessons.modules.quiz;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import trueLessons.TrueLessons.modules.question.Question;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

  Optional<Quiz> findByModuleId(Long moduleId);

  @Query("SELECT DISTINCT q FROM Quiz q LEFT JOIN FETCH q.questions WHERE q.id = :id")
  Optional<Quiz> findWithQuestionsById(@Param("id") Long id);

  @Query("SELECT DISTINCT qu FROM Question qu LEFT JOIN FETCH qu.options WHERE qu.quiz.id = :quizId")
  List<Question> findQuestionsWithOptionsByQuizId(@Param("quizId") Long quizId);
}