package trueLessons.TrueLessons.modules.quiz;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
  Optional<Quiz> findByModuleId(Long moduleId);

  @EntityGraph(attributePaths = {"questions", "questions.options"})
  Optional<Quiz> findWithQuestionsById(Long id);

  @Query("SELECT DISTINCT q FROM Quiz q " +
          "LEFT JOIN FETCH q.questions qu " +
          "LEFT JOIN FETCH qu.options " +
          "WHERE q.id = :id")
  Optional<Quiz> findWithQuestionsAndOptions(@Param("id") Long id);
}