package trueLessons.TrueLessons;

import jakarta.persistence.EntityManager;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import trueLessons.TrueLessons.modules.category.Category;
import trueLessons.TrueLessons.modules.category.CategoryRepository;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.module.ModuleRepository;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LazyLoadingTest {

  @Autowired UserRepository userRepository;
  @Autowired CategoryRepository categoryRepository;
  @Autowired CourseRepository courseRepository;
  @Autowired ModuleRepository moduleRepository;
  @Autowired EntityManager entityManager;
  @Autowired TransactionTemplate transactionTemplate;

  private Long createCourseWithModules() {
    User teacher = userRepository.save(User.builder()
            .name("Lazy Teacher").email("lazy" + System.nanoTime() + "@x.com")
            .role(User.Role.TEACHER).build());
    Category cat = categoryRepository.save(Category.builder()
            .name("LazyCat" + System.nanoTime()).build());
    Course course = courseRepository.save(Course.builder()
            .title("Lazy Course")
            .teacher(teacher)
            .category(cat)
            .startDate(LocalDate.now())
            .build());

    moduleRepository.save(Module.builder()
            .course(course).title("M1").orderIndex(1).build());
    moduleRepository.save(Module.builder()
            .course(course).title("M2").orderIndex(2).build());

    return course.getId();
  }

  @Test
  void accessingLazyCollectionOutsideTransaction_throwsLazyInitializationException() {
    Long courseId = createCourseWithModules();

    Course detached = transactionTemplate.execute(status -> {
      Course c = courseRepository.findById(courseId).orElseThrow();
      assertThat(entityManager.contains(c)).isTrue();
      return c;
    });

    assertThatThrownBy(() -> {
      detached.getModules().size();
    }).isInstanceOf(LazyInitializationException.class);
  }

  @Test
  void accessingCollectionInsideTransaction_works() {
    Long courseId = createCourseWithModules();

    Integer moduleCount = transactionTemplate.execute(status -> {
      Course c = courseRepository.findById(courseId).orElseThrow();
      return c.getModules().size();
    });

    assertThat(moduleCount).isEqualTo(2);
  }

  @Test
  void joinFetch_preloadsCollectionOutsideTransaction() {
    Long courseId = createCourseWithModules();

//    Course detached = transactionTemplate.execute(status ->
//            courseRepository.findWithStructureViaJoinFetch(courseId).orElseThrow());

    Course detached = transactionTemplate.execute(status -> {
      Course c = courseRepository.findWithModulesById(courseId).orElseThrow();
      courseRepository.findModulesWithLessonsByCourseId(courseId);
      return c;
    });

    assertThat(detached.getModules()).hasSize(2);
  }

  @Test
  void entityGraph_preloadsCollectionOutsideTransaction() {
    Long courseId = createCourseWithModules();

//    Course detached = transactionTemplate.execute(status ->
//            courseRepository.findWithStructureById(courseId).orElseThrow());

    Course detached = transactionTemplate.execute(status -> {
      Course c = courseRepository.findWithModulesById(courseId).orElseThrow();
      courseRepository.findModulesWithLessonsByCourseId(courseId);
      return c;
    });

    assertThat(detached.getModules()).hasSize(2);
  }
}