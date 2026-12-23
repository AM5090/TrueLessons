package trueLessons.TrueLessons.modules.enrollment;

import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.course.Course;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
//@Table(name = "enrollments")
@Table(name = "enrollments", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "course_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Enrollment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private LocalDate enrollDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private Status status = Status.ACTIVE;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "course_id", nullable = false)
  private Course course;

  public enum Status {
    ACTIVE, COMPLETED, CANCELLED
  }
}