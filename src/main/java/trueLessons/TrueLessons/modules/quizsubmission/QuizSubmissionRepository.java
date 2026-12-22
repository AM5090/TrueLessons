package trueLessons.TrueLessons.modules.quizsubmission;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
  List<QuizSubmission> findByQuizId(Long quizId);

  List<QuizSubmission> findByStudentId(Long studentId);

  List<QuizSubmission> findByQuizIdAndStudentId(Long quizId, Long studentId);

  @Query("SELECT qs FROM QuizSubmission qs " +
          "JOIN FETCH qs.student " +
          "WHERE qs.quiz.id = :quizId")
  List<QuizSubmission> findByQuizWithStudents(@Param("quizId") Long quizId);
}