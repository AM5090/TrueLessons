package trueLessons.TrueLessons.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.modules.answeroption.AnswerOption;
import trueLessons.TrueLessons.modules.answeroption.AnswerOptionRepository;
import trueLessons.TrueLessons.modules.assignment.Assignment;
import trueLessons.TrueLessons.modules.assignment.AssignmentRepository;
import trueLessons.TrueLessons.modules.category.Category;
import trueLessons.TrueLessons.modules.category.CategoryRepository;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.enrollment.Enrollment;
import trueLessons.TrueLessons.modules.enrollment.EnrollmentRepository;
import trueLessons.TrueLessons.modules.lesson.Lesson;
import trueLessons.TrueLessons.modules.lesson.LessonRepository;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.module.ModuleRepository;
import trueLessons.TrueLessons.modules.profile.Profile;
import trueLessons.TrueLessons.modules.profile.ProfileRepository;
import trueLessons.TrueLessons.modules.question.Question;
import trueLessons.TrueLessons.modules.question.QuestionRepository;
import trueLessons.TrueLessons.modules.quiz.Quiz;
import trueLessons.TrueLessons.modules.quiz.QuizRepository;
import trueLessons.TrueLessons.modules.tag.Tag;
import trueLessons.TrueLessons.modules.tag.TagRepository;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDate;
import java.util.Set;

@Component
@org.springframework.context.annotation.Profile("dev")
public class DataInitializer implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

  private final UserRepository userRepository;
  private final ProfileRepository profileRepository;
  private final CategoryRepository categoryRepository;
  private final TagRepository tagRepository;
  private final CourseRepository courseRepository;
  private final ModuleRepository moduleRepository;
  private final LessonRepository lessonRepository;
  private final AssignmentRepository assignmentRepository;
  private final EnrollmentRepository enrollmentRepository;
  private final QuizRepository quizRepository;
  private final QuestionRepository questionRepository;
  private final AnswerOptionRepository answerOptionRepository;

  public DataInitializer(UserRepository userRepository,
                         ProfileRepository profileRepository,
                         CategoryRepository categoryRepository,
                         TagRepository tagRepository,
                         CourseRepository courseRepository,
                         ModuleRepository moduleRepository,
                         LessonRepository lessonRepository,
                         AssignmentRepository assignmentRepository,
                         EnrollmentRepository enrollmentRepository,
                         QuizRepository quizRepository,
                         QuestionRepository questionRepository,
                         AnswerOptionRepository answerOptionRepository) {
    this.userRepository = userRepository;
    this.profileRepository = profileRepository;
    this.categoryRepository = categoryRepository;
    this.tagRepository = tagRepository;
    this.courseRepository = courseRepository;
    this.moduleRepository = moduleRepository;
    this.lessonRepository = lessonRepository;
    this.assignmentRepository = assignmentRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.quizRepository = quizRepository;
    this.questionRepository = questionRepository;
    this.answerOptionRepository = answerOptionRepository;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (userRepository.count() > 0) {
      log.info("Demo data already present, skipping initialization");
      return;
    }

    User teacher = userRepository.save(User.builder()
            .name("Иван Преподаватель")
            .email("teacher@example.com")
            .role(User.Role.TEACHER)
            .build());

    User student = userRepository.save(User.builder()
            .name("Анна Студент")
            .email("student@example.com")
            .role(User.Role.STUDENT)
            .build());

    profileRepository.save(Profile.builder()
            .user(teacher)
            .bio("Преподаватель ORM и Hibernate")
            .avatarUrl("https://example.com/teacher.png")
            .build());

    profileRepository.save(Profile.builder()
            .user(student)
            .bio("Студент курса")
            .avatarUrl("https://example.com/student.png")
            .build());

    Category category = categoryRepository.save(Category.builder()
            .name("Программирование")
            .build());

    Tag javaTag = tagRepository.save(Tag.builder().name("Java").build());
    Tag hibernateTag = tagRepository.save(Tag.builder().name("Hibernate").build());
    Tag beginnerTag = tagRepository.save(Tag.builder().name("Beginner").build());

    Course course = Course.builder()
            .title("Основы Hibernate")
            .description("Курс по ORM и JPA/Hibernate")
            .duration(40)
            .startDate(LocalDate.now())
            .teacher(teacher)
            .category(category)
            .tags(Set.of(javaTag, hibernateTag, beginnerTag))
            .build();
    course = courseRepository.save(course);

    Module module1 = moduleRepository.save(Module.builder()
            .course(course)
            .title("Введение в ORM")
            .orderIndex(1)
            .description("Основные понятия")
            .build());

    Module module2 = moduleRepository.save(Module.builder()
            .course(course)
            .title("Связи и ленивая загрузка")
            .orderIndex(2)
            .description("OneToMany, ManyToOne, Lazy Loading")
            .build());

    Lesson lesson1 = lessonRepository.save(Lesson.builder()
            .module(module1)
            .title("Что такое ORM")
            .content("Теоретический материал...")
            .videoUrl("https://example.com/lesson1")
            .build());

    Lesson lesson2 = lessonRepository.save(Lesson.builder()
            .module(module2)
            .title("Lazy vs Eager")
            .content("Разбираем FetchType...")
            .videoUrl("https://example.com/lesson2")
            .build());

    assignmentRepository.save(Assignment.builder()
            .lesson(lesson1)
            .title("Домашнее задание 1")
            .description("Настроить JPA-сущности")
            .dueDate(LocalDate.now().plusDays(7))
            .maxScore(100)
            .build());

    Quiz quiz = quizRepository.save(Quiz.builder()
            .module(module2)
            .title("Тест по ленивой загрузке")
            .timeLimit(15)
            .build());

    Question q1 = questionRepository.save(Question.builder()
            .quiz(quiz)
            .text("Что по умолчанию для @OneToMany?")
            .type(Question.Type.SINGLE_CHOICE)
            .build());

    answerOptionRepository.save(AnswerOption.builder()
            .question(q1).text("LAZY").isCorrect(true).build());
    answerOptionRepository.save(AnswerOption.builder()
            .question(q1).text("EAGER").isCorrect(false).build());

    Question q2 = questionRepository.save(Question.builder()
            .quiz(quiz)
            .text("Что по умолчанию для @ManyToOne?")
            .type(Question.Type.SINGLE_CHOICE)
            .build());

    answerOptionRepository.save(AnswerOption.builder()
            .question(q2).text("EAGER").isCorrect(true).build());
    answerOptionRepository.save(AnswerOption.builder()
            .question(q2).text("LAZY").isCorrect(false).build());

    enrollmentRepository.save(Enrollment.builder()
            .user(student)
            .course(course)
            .enrollDate(LocalDate.now())
            .status(Enrollment.Status.ACTIVE)
            .build());

    log.info("Demo data initialized: teacher={}, student={}, course={}",
            teacher.getEmail(), student.getEmail(), course.getTitle());
  }
}