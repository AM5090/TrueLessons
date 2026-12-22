package trueLessons.TrueLessons.modules.module;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ModuleRepository extends JpaRepository<Module, Long> {
  List<Module> findByCourseIdOrderByOrderIndexAsc(Long courseId);

  @EntityGraph(attributePaths = {"lessons"})
  Optional<Module> findWithLessonsById(Long id);

  @Query("SELECT DISTINCT m FROM Module m " +
          "LEFT JOIN FETCH m.lessons " +
          "LEFT JOIN FETCH m.quiz " +
          "WHERE m.id = :id")
  Optional<Module> findWithLessonsAndQuiz(@Param("id") Long id);
}