package trueLessons.TrueLessons.modules.submission;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
  List<Submission> findByAssignmentId(Long assignmentId);

  List<Submission> findByStudentId(Long studentId);

  Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

  boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

  @Query("SELECT s FROM Submission s " +
          "JOIN FETCH s.student " +
          "WHERE s.assignment.id = :assignmentId")
  List<Submission> findByAssignmentWithStudents(@Param("assignmentId") Long assignmentId);
}