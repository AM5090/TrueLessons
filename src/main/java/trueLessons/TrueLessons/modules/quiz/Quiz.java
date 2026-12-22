package trueLessons.TrueLessons.modules.quiz;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.question.Question;
import trueLessons.TrueLessons.modules.quizsubmission.QuizSubmission;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "quizzes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Quiz {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String title;

  private Integer timeLimit;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "module_id", nullable = false, unique = true)
  private Module module;

  @OneToMany(mappedBy = "quiz", fetch = FetchType.LAZY,
          cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<Question> questions = new ArrayList<>();

  @OneToMany(mappedBy = "quiz", fetch = FetchType.LAZY)
  @Builder.Default
  private List<QuizSubmission> submissions = new ArrayList<>();
}