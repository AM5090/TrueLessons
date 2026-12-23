package trueLessons.TrueLessons.modules.user;

import java.util.ArrayList;
import java.util.List;
import trueLessons.TrueLessons.modules.profile.Profile;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.enrollment.Enrollment;
import trueLessons.TrueLessons.modules.submission.Submission;
import trueLessons.TrueLessons.modules.quizsubmission.QuizSubmission;
import trueLessons.TrueLessons.modules.coursereview.CourseReview;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Column(nullable = false)
  private String name;

  @Email
  @NotBlank
  @Column(nullable = false, unique = true)
  private String email;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private Role role = Role.STUDENT;

  @OneToOne(mappedBy = "user", fetch = FetchType.LAZY,
          cascade = CascadeType.ALL, orphanRemoval = true)
  private Profile profile;

  @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
  @Builder.Default
  private List<Course> coursesTaught = new ArrayList<>();

  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
  @Builder.Default
  private List<Enrollment> enrollments = new ArrayList<>();

  @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
  @Builder.Default
  private List<Submission> submissions = new ArrayList<>();

  @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
  @Builder.Default
  private List<QuizSubmission> quizSubmissions = new ArrayList<>();

  @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
  @Builder.Default
  private List<CourseReview> reviews = new ArrayList<>();

  public enum Role {
    STUDENT, TEACHER, ADMIN
  }
}