package trueLessons.TrueLessons.modules.submission;

import trueLessons.TrueLessons.modules.assignment.Assignment;
import trueLessons.TrueLessons.modules.user.User;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "submissions", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "assignment_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Submission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private LocalDateTime submittedAt;

  @Column(columnDefinition = "TEXT")
  private String content;

  private Integer score;

  @Column(columnDefinition = "TEXT")
  private String feedback;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "assignment_id", nullable = false)
  private Assignment assignment;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "student_id", nullable = false)
  private User student;
}