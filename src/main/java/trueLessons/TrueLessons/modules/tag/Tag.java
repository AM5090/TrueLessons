package trueLessons.TrueLessons.modules.tag;

import java.util.HashSet;
import java.util.Set;
import trueLessons.TrueLessons.modules.course.Course;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "tags")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tag {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false, unique = true)
  private String name;

  @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
  @Builder.Default
  private Set<Course> courses = new HashSet<>();
}