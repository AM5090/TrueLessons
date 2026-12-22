package trueLessons.TrueLessons.modules.assignment;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
  List<Assignment> findByLessonId(Long lessonId);

  @EntityGraph(attributePaths = {"submissions"})
  Optional<Assignment> findWithSubmissionsById(Long id);

  @Query("SELECT DISTINCT a FROM Assignment a " +
          "LEFT JOIN FETCH a.submissions s " +
          "LEFT JOIN FETCH s.student " +
          "WHERE a.id = :id")
  Optional<Assignment> findWithSubmissionsAndStudents(@Param("id") Long id);
}