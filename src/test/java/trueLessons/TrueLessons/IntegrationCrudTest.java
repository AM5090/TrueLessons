package trueLessons.TrueLessons;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.assignment.Assignment;
import trueLessons.TrueLessons.modules.assignment.AssignmentRepository;
import trueLessons.TrueLessons.modules.category.Category;
import trueLessons.TrueLessons.modules.category.CategoryRepository;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.course.CourseService;
import trueLessons.TrueLessons.modules.enrollment.EnrollmentRepository;
import trueLessons.TrueLessons.modules.enrollment.EnrollmentService;
import trueLessons.TrueLessons.modules.enrollment.dto.EnrollmentRequest;
import trueLessons.TrueLessons.modules.lesson.Lesson;
import trueLessons.TrueLessons.modules.lesson.LessonRepository;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.module.ModuleRepository;
import trueLessons.TrueLessons.modules.submission.SubmissionService;
import trueLessons.TrueLessons.modules.submission.dto.SubmissionRequest;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class IntegrationCrudTest {

  @Autowired UserRepository userRepository;
  @Autowired CategoryRepository categoryRepository;
  @Autowired CourseRepository courseRepository;
  @Autowired ModuleRepository moduleRepository;
  @Autowired LessonRepository lessonRepository;
  @Autowired AssignmentRepository assignmentRepository;
  @Autowired EnrollmentRepository enrollmentRepository;
  @Autowired CourseService courseService;
  @Autowired EnrollmentService enrollmentService;
  @Autowired SubmissionService submissionService;
  @Autowired EntityManager entityManager;

  private User newTeacher() {
    return userRepository.save(User.builder()
            .name("Test Teacher").email("t" + System.nanoTime() + "@x.com")
            .role(User.Role.TEACHER).build());
  }

  private User newStudent() {
    return userRepository.save(User.builder()
            .name("Test Student").email("s" + System.nanoTime() + "@x.com")
            .role(User.Role.STUDENT).build());
  }

  private Course newCourseWithStructure(User teacher) {
    Category cat = categoryRepository.save(Category.builder()
            .name("Cat" + System.nanoTime()).build());
    Course course = Course.builder()
            .title("Course " + System.nanoTime())
            .description("desc")
            .duration(10)
            .startDate(LocalDate.now())
            .teacher(teacher)
            .category(cat)
            .build();
    course = courseRepository.save(course);

    Module m = moduleRepository.save(Module.builder()
            .course(course).title("M1").orderIndex(1).build());
    Lesson l = lessonRepository.save(Lesson.builder()
            .module(m).title("L1").content("c").build());
    assignmentRepository.save(Assignment.builder()
            .lesson(l).title("A1").maxScore(100).build());
    return course;
  }

  @Test
  void createCourseWithModulesAndLessons_cascades() {
    User teacher = newTeacher();
    Course course = newCourseWithStructure(teacher);

    entityManager.flush();
    entityManager.clear();

    Course loaded = courseRepository.findWithModulesById(course.getId()).orElseThrow();
    courseRepository.findModulesWithLessonsByCourseId(course.getId());
    assertThat(loaded.getModules()).hasSize(1);
    assertThat(loaded.getModules().getFirst().getLessons()).hasSize(1);
    assertThat(assignmentRepository.findAll()).hasSize(1);
  }

  @Test
  void readCourse_returnsSameData() {
    User teacher = newTeacher();
    Course course = newCourseWithStructure(teacher);

    Course loaded = courseRepository.findById(course.getId()).orElseThrow();
    assertThat(loaded.getTitle()).startsWith("Course ");
    assertThat(loaded.getTeacher().getId()).isEqualTo(teacher.getId());
  }

  @Test
  void updateCourse_changesTitle() {
    User teacher = newTeacher();
    Course course = newCourseWithStructure(teacher);

    course.setTitle("Updated title");
    courseRepository.saveAndFlush(course);

    Course loaded = courseRepository.findById(course.getId()).orElseThrow();
    assertThat(loaded.getTitle()).isEqualTo("Updated title");
  }

  @Test
  void deleteCourse_removesModulesLessonsAssignments() {
    User teacher = newTeacher();
    Course course = newCourseWithStructure(teacher);
    Long courseId = course.getId();

    entityManager.flush();
    entityManager.clear();

    Course toDelete = courseRepository.findWithModulesById(courseId).orElseThrow();
    courseRepository.delete(toDelete);
    courseRepository.flush();

    assertThat(courseRepository.findById(courseId)).isEmpty();
    assertThat(moduleRepository.findAll()).isEmpty();
    assertThat(lessonRepository.findAll()).isEmpty();
    assertThat(assignmentRepository.findAll()).isEmpty();
  }

  @Test
  void enrollStudent_enforcesUniqueness() {
    User teacher = newTeacher();
    User student = newStudent();
    Course course = newCourseWithStructure(teacher);

    enrollmentService.enroll(new EnrollmentRequest(student.getId(), course.getId()));

    assertThatThrownBy(() ->
            enrollmentService.enroll(new EnrollmentRequest(student.getId(), course.getId())))
            .isInstanceOf(ConflictException.class);
    assertThat(enrollmentRepository.existsByUserIdAndCourseId(student.getId(), course.getId()))
            .isTrue();
  }

  @Test
  void submitAssignment_enforcesUniqueness() {
    User teacher = newTeacher();
    User student = newStudent();
    newCourseWithStructure(teacher);
    Assignment assignment = assignmentRepository.findAll().getFirst();

    submissionService.submit(new SubmissionRequest(
            assignment.getId(), student.getId(), "my answer"));

    assertThatThrownBy(() -> submissionService.submit(new SubmissionRequest(
            assignment.getId(), student.getId(), "second attempt")))
            .isInstanceOf(ConflictException.class);
  }

  @Test
  void findCourseById_throwsWhenMissing() {
    assertThatThrownBy(() -> courseService.findById(999999L))
            .isInstanceOf(NotFoundException.class);
  }
}