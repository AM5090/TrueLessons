package trueLessons.TrueLessons.modules.course;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.category.CategoryRepository;
import trueLessons.TrueLessons.modules.course.dto.CourseRequest;
import trueLessons.TrueLessons.modules.enrollment.EnrollmentRepository;
import trueLessons.TrueLessons.modules.coursereview.CourseReviewRepository;
import trueLessons.TrueLessons.modules.tag.TagRepository;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

  @Mock CourseRepository courseRepository;
  @Mock UserRepository userRepository;
  @Mock CategoryRepository categoryRepository;
  @Mock TagRepository tagRepository;
  @Mock EnrollmentRepository enrollmentRepository;
  @Mock CourseReviewRepository courseReviewRepository;
  @InjectMocks CourseService courseService;

  private CourseRequest request(Long teacherId) {
    return new CourseRequest("Title", "Desc", 10, null, teacherId, null, null);
  }

  @Test
  void create_throwsValidation_whenTeacherIsNotTeacher() {
    User student = User.builder().id(1L).role(User.Role.STUDENT).build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(student));

    assertThatThrownBy(() -> courseService.create(request(1L)))
            .isInstanceOf(ValidationException.class);
    verify(courseRepository, never()).save(any());
  }

  @Test
  void create_throwsNotFound_whenTeacherMissing() {
    when(userRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> courseService.create(request(1L)))
            .isInstanceOf(NotFoundException.class);
  }

  @Test
  void findById_throwsNotFound_whenMissing() {
    when(courseRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> courseService.findById(99L))
            .isInstanceOf(NotFoundException.class);
  }

  @Test
  void delete_throwsConflict_whenHasEnrollments() {
    Course course = Course.builder().id(1L).title("C").build();
    when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
    when(enrollmentRepository.findByCourseId(1L)).thenReturn(List.of(mock(
            trueLessons.TrueLessons.modules.enrollment.Enrollment.class)));

    assertThatThrownBy(() -> courseService.delete(1L))
            .isInstanceOf(trueLessons.TrueLessons.common.exception.ConflictException.class);
    verify(courseRepository, never()).delete(any());
  }
}