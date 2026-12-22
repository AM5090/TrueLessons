package trueLessons.TrueLessons.modules.coursereview;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.coursereview.dto.CourseReviewRequest;
import trueLessons.TrueLessons.modules.coursereview.dto.CourseReviewResponse;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CourseReviewService {

  private final CourseReviewRepository courseReviewRepository;
  private final CourseRepository courseRepository;
  private final UserRepository userRepository;

  public CourseReviewService(CourseReviewRepository courseReviewRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository) {
    this.courseReviewRepository = courseReviewRepository;
    this.courseRepository = courseRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public CourseReviewResponse create(CourseReviewRequest req) {
    User student = userRepository.findById(req.studentId())
            .orElseThrow(() -> new NotFoundException("User", req.studentId()));
    if (student.getRole() != User.Role.STUDENT) {
      throw new ValidationException("User " + req.studentId() + " is not a STUDENT");
    }

    Course course = courseRepository.findById(req.courseId())
            .orElseThrow(() -> new NotFoundException("Course", req.courseId()));

    if (courseReviewRepository.existsByCourseIdAndStudentId(req.courseId(), req.studentId())) {
      throw new ConflictException("Student " + req.studentId()
              + " already reviewed course " + req.courseId());
    }

    CourseReview review = CourseReview.builder()
            .course(course)
            .student(student)
            .rating(req.rating())
            .comment(req.comment())
            .createdAt(LocalDateTime.now())
            .build();

    return toResponse(courseReviewRepository.save(review));
  }

  public List<CourseReviewResponse> findByCourse(Long courseId) {
    if (!courseRepository.existsById(courseId)) {
      throw new NotFoundException("Course", courseId);
    }
    return courseReviewRepository.findByCourseId(courseId).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  public List<CourseReviewResponse> findByStudent(Long studentId) {
    if (!userRepository.existsById(studentId)) {
      throw new NotFoundException("User", studentId);
    }
    return courseReviewRepository.findByStudentId(studentId).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public void delete(Long id) {
    CourseReview r = courseReviewRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("CourseReview", id));
    courseReviewRepository.delete(r);
  }

  private CourseReviewResponse toResponse(CourseReview r) {
    return new CourseReviewResponse(
            r.getId(),
            r.getCourse() != null ? r.getCourse().getId() : null,
            r.getStudent() != null ? r.getStudent().getId() : null,
            r.getStudent() != null ? r.getStudent().getName() : null,
            r.getRating(),
            r.getComment(),
            r.getCreatedAt()
    );
  }
}