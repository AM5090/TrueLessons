package trueLessons.TrueLessons.modules.course;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.query.Param;
import trueLessons.TrueLessons.modules.module.Module;

public interface CourseRepository extends JpaRepository<Course, Long> {
  List<Course> findByCategoryId(Long categoryId);

  List<Course> findByTeacherId(Long teacherId);

  List<Course> findByTitleContainingIgnoreCase(String part);

//  @EntityGraph(attributePaths = {"modules", "modules.lessons"})
//  Optional<Course> findWithStructureById(Long id);

//  @Query("SELECT DISTINCT c FROM Course c " +
//          "LEFT JOIN FETCH c.modules m " +
//          "LEFT JOIN FETCH m.lessons " +
//          "WHERE c.id = :id")
//  Optional<Course> findWithStructureViaJoinFetch(@Param("id") Long id);

  @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.modules WHERE c.id = :id")
  Optional<Course> findWithModulesById(@Param("id") Long id);

  @Query("SELECT DISTINCT m FROM Module m LEFT JOIN FETCH m.lessons WHERE m.course.id = :courseId")
  List<Module> findModulesWithLessonsByCourseId(@Param("courseId") Long courseId);

  @Query("SELECT DISTINCT c FROM Course c " +
          "LEFT JOIN FETCH c.tags " +
          "WHERE c.category.id = :categoryId")
  List<Course> findByCategoryWithTags(@Param("categoryId") Long categoryId);
}