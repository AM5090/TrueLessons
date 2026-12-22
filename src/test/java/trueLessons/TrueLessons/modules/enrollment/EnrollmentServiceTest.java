package trueLessons.TrueLessons.modules.enrollment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.enrollment.dto.EnrollmentRequest;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

  @Mock EnrollmentRepository enrollmentRepository;
  @Mock UserRepository userRepository;
  @Mock CourseRepository courseRepository;
  @InjectMocks EnrollmentService enrollmentService;

  @Test
  void enroll_throwsConflict_whenAlreadyEnrolled() {
    User student = User.builder().id(1L).role(User.Role.STUDENT).build();
    Course course = Course.builder().id(2L).title("C").build();

    when(userRepository.findById(1L)).thenReturn(Optional.of(student));
    when(courseRepository.findById(2L)).thenReturn(Optional.of(course));
    when(enrollmentRepository.existsByUserIdAndCourseId(1L, 2L)).thenReturn(true);

    assertThatThrownBy(() -> enrollmentService.enroll(new EnrollmentRequest(1L, 2L)))
            .isInstanceOf(ConflictException.class);

    verify(enrollmentRepository, never()).save(any());
  }

  @Test
  void enroll_throwsValidation_whenUserIsNotStudent() {
    User teacher = User.builder().id(1L).role(User.Role.TEACHER).build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));

    assertThatThrownBy(() -> enrollmentService.enroll(new EnrollmentRequest(1L, 2L)))
            .isInstanceOf(ValidationException.class);
    verifyNoInteractions(courseRepository);
  }

  @Test
  void enroll_throwsNotFound_whenCourseMissing() {
    User student = User.builder().id(1L).role(User.Role.STUDENT).build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(student));
    when(courseRepository.findById(2L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> enrollmentService.enroll(new EnrollmentRequest(1L, 2L)))
            .isInstanceOf(NotFoundException.class);
  }
}