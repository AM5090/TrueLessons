package trueLessons.TrueLessons.modules.coursereview;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.coursereview.dto.CourseReviewRequest;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseReviewServiceTest {

  @Mock CourseReviewRepository courseReviewRepository;
  @Mock CourseRepository courseRepository;
  @Mock UserRepository userRepository;
  @InjectMocks CourseReviewService courseReviewService;

  @Test
  void create_throwsValidation_whenNotStudent() {
    User teacher = User.builder().id(1L).role(User.Role.TEACHER).build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(teacher));

    assertThatThrownBy(() -> courseReviewService.create(
            new CourseReviewRequest(2L, 1L, 5, "ok")))
            .isInstanceOf(ValidationException.class);
  }

  @Test
  void create_throwsConflict_whenAlreadyReviewed() {
    User student = User.builder().id(1L).role(User.Role.STUDENT).build();
    Course course = Course.builder().id(2L).title("C").build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(student));
    when(courseRepository.findById(2L)).thenReturn(Optional.of(course));
    when(courseReviewRepository.existsByCourseIdAndStudentId(2L, 1L)).thenReturn(true);

    assertThatThrownBy(() -> courseReviewService.create(
            new CourseReviewRequest(2L, 1L, 5, "ok")))
            .isInstanceOf(ConflictException.class);
    verify(courseReviewRepository, never()).save(any());
  }
}