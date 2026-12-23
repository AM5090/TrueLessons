package trueLessons.TrueLessons.modules.course;

import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.modules.enrollment.EnrollmentRepository;
import trueLessons.TrueLessons.modules.coursereview.CourseReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.category.Category;
import trueLessons.TrueLessons.modules.category.CategoryRepository;
import trueLessons.TrueLessons.modules.course.dto.CourseRequest;
import trueLessons.TrueLessons.modules.course.dto.CourseResponse;
import trueLessons.TrueLessons.modules.tag.Tag;
import trueLessons.TrueLessons.modules.tag.TagRepository;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CourseService {

  private final CourseRepository courseRepository;
  private final EnrollmentRepository enrollmentRepository;
  private final CourseReviewRepository courseReviewRepository;
  private final UserRepository userRepository;
  private final CategoryRepository categoryRepository;
  private final TagRepository tagRepository;

  public CourseService(CourseRepository courseRepository,
                       UserRepository userRepository,
                       CategoryRepository categoryRepository,
                       TagRepository tagRepository,
                       EnrollmentRepository enrollmentRepository,
                       CourseReviewRepository courseReviewRepository) {
    this.courseRepository = courseRepository;
    this.userRepository = userRepository;
    this.categoryRepository = categoryRepository;
    this.tagRepository = tagRepository;
    this.enrollmentRepository = enrollmentRepository;
    this.courseReviewRepository = courseReviewRepository;
  }

  @Transactional
  public CourseResponse create(CourseRequest req) {
    User teacher = userRepository.findById(req.teacherId())
            .orElseThrow(() -> new NotFoundException("Teacher", req.teacherId()));
    if (teacher.getRole() != User.Role.TEACHER) {
      throw new trueLessons.TrueLessons.common.exception.ValidationException(
              "User with id " + req.teacherId() + " is not a TEACHER");
    }

    Category category = null;
    if (req.categoryId() != null) {
      category = categoryRepository.findById(req.categoryId())
              .orElseThrow(() -> new NotFoundException("Category", req.categoryId()));
    }

    Course course = Course.builder()
            .title(req.title())
            .description(req.description())
            .duration(req.duration())
            .startDate(req.startDate())
            .teacher(teacher)
            .category(category)
            .build();

    if (req.tagIds() != null && !req.tagIds().isEmpty()) {
      Set<Tag> tags = new HashSet<>(tagRepository.findAllById(req.tagIds()));
      course.setTags(tags);
    }

    Course saved = courseRepository.save(course);
    return toResponse(saved);
  }

  public List<CourseResponse> findAll() {
    return courseRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  public CourseResponse findById(Long id) {
    Course course = courseRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Course", id));
    return toResponse(course);
  }

//  public CourseResponse findWithStructure(Long id) {
//    Course course = courseRepository.findWithStructureViaJoinFetch(id)
//            .orElseThrow(() -> new NotFoundException("Course", id));
//    return toResponse(course);
//  }

  public CourseResponse findWithStructure(Long id) {
    Course course = courseRepository.findWithModulesById(id)
            .orElseThrow(() -> new NotFoundException("Course", id));
    courseRepository.findModulesWithLessonsByCourseId(id);
    return toResponse(course);
  }

  @Transactional
  public CourseResponse update(Long id, CourseRequest req) {
    Course course = courseRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Course", id));

    course.setTitle(req.title());
    course.setDescription(req.description());
    course.setDuration(req.duration());
    course.setStartDate(req.startDate());

    if (req.teacherId() != null) {
      User teacher = userRepository.findById(req.teacherId())
              .orElseThrow(() -> new NotFoundException("Teacher", req.teacherId()));
      if (teacher.getRole() != User.Role.TEACHER) {
        throw new trueLessons.TrueLessons.common.exception.ValidationException(
                "User with id " + req.teacherId() + " is not a TEACHER");
      }
      course.setTeacher(teacher);
    }

    if (req.categoryId() != null) {
      Category category = categoryRepository.findById(req.categoryId())
              .orElseThrow(() -> new NotFoundException("Category", req.categoryId()));
      course.setCategory(category);
    }

    if (req.tagIds() != null) {
      Set<Tag> tags = new HashSet<>(tagRepository.findAllById(req.tagIds()));
      course.setTags(tags);
    }

    return toResponse(courseRepository.save(course));
  }

  @Transactional
  public void delete(Long id) {
    Course course = courseRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Course", id));
    if (!enrollmentRepository.findByCourseId(id).isEmpty()
            || !courseReviewRepository.findByCourseId(id).isEmpty()) {
      throw new ConflictException(
              "Course " + id + " has enrollments or reviews and cannot be deleted");
    }

    courseRepository.delete(course);
  }

  private CourseResponse toResponse(Course c) {
    return new CourseResponse(
            c.getId(),
            c.getTitle(),
            c.getDescription(),
            c.getDuration(),
            c.getStartDate(),
            c.getTeacher() != null ? c.getTeacher().getId() : null,
            c.getTeacher() != null ? c.getTeacher().getName() : null,
            c.getCategory() != null ? c.getCategory().getId() : null,
            c.getCategory() != null ? c.getCategory().getName() : null
    );
  }
}