package trueLessons.TrueLessons.modules.lesson;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
  List<Lesson> findByModuleId(Long moduleId);

  @EntityGraph(attributePaths = {"assignments"})
  Optional<Lesson> findWithAssignmentsById(Long id);

  @Query("SELECT DISTINCT l FROM Lesson l " +
          "LEFT JOIN FETCH l.assignments a " +
          "LEFT JOIN FETCH a.submissions " +
          "WHERE l.id = :id")
  Optional<Lesson> findWithAssignmentsAndSubmissions(@Param("id") Long id);
}