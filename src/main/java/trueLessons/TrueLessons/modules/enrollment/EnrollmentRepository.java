package trueLessons.TrueLessons.modules.enrollment;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
  List<Enrollment> findByCourseId(Long courseId);

  List<Enrollment> findByUserId(Long userId);

  Optional<Enrollment> findByUserIdAndCourseId(Long userId, Long courseId);

  boolean existsByUserIdAndCourseId(Long userId, Long courseId);

  @Query("SELECT e FROM Enrollment e " +
          "JOIN FETCH e.user " +
          "WHERE e.course.id = :courseId")
  List<Enrollment> findByCourseWithUsers(@Param("courseId") Long courseId);

  @Query("SELECT e FROM Enrollment e " +
          "JOIN FETCH e.course " +
          "WHERE e.user.id = :userId")
  List<Enrollment> findByUserWithCourses(@Param("userId") Long userId);
}