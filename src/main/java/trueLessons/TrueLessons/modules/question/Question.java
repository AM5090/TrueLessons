package trueLessons.TrueLessons.modules.question;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.quiz.Quiz;
import trueLessons.TrueLessons.modules.answeroption.AnswerOption;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "questions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Question {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String text;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private Type type = Type.SINGLE_CHOICE;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "quiz_id", nullable = false)
  private Quiz quiz;

  @OneToMany(mappedBy = "question", fetch = FetchType.LAZY,
          cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<AnswerOption> options = new ArrayList<>();

  public enum Type {
    SINGLE_CHOICE, MULTIPLE_CHOICE
  }
}