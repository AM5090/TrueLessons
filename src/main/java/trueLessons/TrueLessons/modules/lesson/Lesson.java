package trueLessons.TrueLessons.modules.lesson;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.assignment.Assignment;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "lessons")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Lesson {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String content;

  private String videoUrl;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "module_id", nullable = false)
  private Module module;

  @OneToMany(mappedBy = "lesson", fetch = FetchType.LAZY,
          cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<Assignment> assignments = new ArrayList<>();
}