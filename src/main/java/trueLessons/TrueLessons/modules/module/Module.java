package trueLessons.TrueLessons.modules.module;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.lesson.Lesson;
import trueLessons.TrueLessons.modules.quiz.Quiz;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "modules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Module {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String title;

  private Integer orderIndex;

  @Column(columnDefinition = "TEXT")
  private String description;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "course_id", nullable = false)
  private Course course;

  @OneToMany(mappedBy = "module", fetch = FetchType.LAZY,
          cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<Lesson> lessons = new ArrayList<>();

  @OneToOne(mappedBy = "module", fetch = FetchType.LAZY)
  private Quiz quiz;
}