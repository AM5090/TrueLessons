package trueLessons.TrueLessons.modules.question;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
  List<Question> findByQuizId(Long quizId);

  @EntityGraph(attributePaths = {"options"})
  Optional<Question> findWithOptionsById(Long id);

  @Query("SELECT DISTINCT q FROM Question q " +
          "LEFT JOIN FETCH q.options " +
          "WHERE q.quiz.id = :quizId")
  List<Question> findByQuizWithOptions(@Param("quizId") Long quizId);
}