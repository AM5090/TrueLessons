package trueLessons.TrueLessons.modules.assignment;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.lesson.Lesson;
import trueLessons.TrueLessons.modules.submission.Submission;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "assignments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Assignment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String description;

  private LocalDate dueDate;

  @Column(nullable = false)
  @Builder.Default
  private Integer maxScore = 100;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "lesson_id", nullable = false)
  private Lesson lesson;

  @OneToMany(mappedBy = "assignment", fetch = FetchType.LAZY)
  @Builder.Default
  private List<Submission> submissions = new ArrayList<>();
}