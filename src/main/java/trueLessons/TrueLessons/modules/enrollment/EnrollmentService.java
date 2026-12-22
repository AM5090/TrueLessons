package trueLessons.TrueLessons.modules.enrollment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.enrollment.dto.EnrollmentRequest;
import trueLessons.TrueLessons.modules.enrollment.dto.EnrollmentResponse;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {

  private final EnrollmentRepository enrollmentRepository;
  private final UserRepository userRepository;
  private final CourseRepository courseRepository;

  public EnrollmentService(EnrollmentRepository enrollmentRepository,
                           UserRepository userRepository,
                           CourseRepository courseRepository) {
    this.enrollmentRepository = enrollmentRepository;
    this.userRepository = userRepository;
    this.courseRepository = courseRepository;
  }

  @Transactional
  public EnrollmentResponse enroll(EnrollmentRequest req) {
    User user = userRepository.findById(req.userId())
            .orElseThrow(() -> new NotFoundException("User", req.userId()));
    if (user.getRole() != User.Role.STUDENT) {
      throw new trueLessons.TrueLessons.common.exception.ValidationException(
              "User with id " + req.userId() + " is not a STUDENT");
    }

    Course course = courseRepository.findById(req.courseId())
            .orElseThrow(() -> new NotFoundException("Course", req.courseId()));

    if (enrollmentRepository.existsByUserIdAndCourseId(req.userId(), req.courseId())) {
      throw new ConflictException("User " + req.userId()
              + " is already enrolled in course " + req.courseId());
    }

    Enrollment enrollment = Enrollment.builder()
            .user(user)
            .course(course)
            .enrollDate(LocalDate.now())
            .status(Enrollment.Status.ACTIVE)
            .build();

    return toResponse(enrollmentRepository.save(enrollment));
  }

  @Transactional
  public void unenroll(Long userId, Long courseId) {
    Enrollment enrollment = enrollmentRepository
            .findByUserIdAndCourseId(userId, courseId)
            .orElseThrow(() -> new NotFoundException(
                    "Enrollment for user " + userId + " and course " + courseId));
    enrollmentRepository.delete(enrollment);
  }

  public List<EnrollmentResponse> findByCourse(Long courseId) {
    if (!courseRepository.existsById(courseId)) {
      throw new NotFoundException("Course", courseId);
    }
    return enrollmentRepository.findByCourseWithUsers(courseId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  public List<EnrollmentResponse> findByUser(Long userId) {
    if (!userRepository.existsById(userId)) {
      throw new NotFoundException("User", userId);
    }
    return enrollmentRepository.findByUserWithCourses(userId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  @Transactional
  public EnrollmentResponse updateStatus(Long id, Enrollment.Status status) {
    Enrollment enrollment = enrollmentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Enrollment", id));
    enrollment.setStatus(status);
    return toResponse(enrollmentRepository.save(enrollment));
  }

  private EnrollmentResponse toResponse(Enrollment e) {
    return new EnrollmentResponse(
            e.getId(),
            e.getUser() != null ? e.getUser().getId() : null,
            e.getUser() != null ? e.getUser().getName() : null,
            e.getCourse() != null ? e.getCourse().getId() : null,
            e.getCourse() != null ? e.getCourse().getTitle() : null,
            e.getEnrollDate(),
            e.getStatus() != null ? e.getStatus().name() : null
    );
  }
}