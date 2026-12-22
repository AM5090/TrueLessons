package trueLessons.TrueLessons.modules.category;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.course.Course;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Category {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false, unique = true)
  private String name;

  @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
  @Builder.Default
  private List<Course> courses = new ArrayList<>();
}