package trueLessons.TrueLessons.modules.quizsubmission;

import trueLessons.TrueLessons.modules.quiz.Quiz;
import trueLessons.TrueLessons.modules.user.User;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_submissions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuizSubmission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Integer score;

  @Column(nullable = false)
  private LocalDateTime takenAt;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "quiz_id", nullable = false)
  private Quiz quiz;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "student_id", nullable = false)
  private User student;
}