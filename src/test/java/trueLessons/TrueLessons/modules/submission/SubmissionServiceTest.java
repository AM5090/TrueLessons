package trueLessons.TrueLessons.modules.submission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.assignment.Assignment;
import trueLessons.TrueLessons.modules.assignment.AssignmentRepository;
import trueLessons.TrueLessons.modules.submission.dto.GradeRequest;
import trueLessons.TrueLessons.modules.submission.dto.SubmissionRequest;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

  @Mock SubmissionRepository submissionRepository;
  @Mock AssignmentRepository assignmentRepository;
  @Mock UserRepository userRepository;
  @InjectMocks SubmissionService submissionService;

  @Test
  void submit_throwsConflict_whenAlreadySubmitted() {
    User student = User.builder().id(1L).role(User.Role.STUDENT).build();
    Assignment assignment = Assignment.builder().id(2L).maxScore(100).build();

    when(userRepository.findById(1L)).thenReturn(Optional.of(student));
    when(assignmentRepository.findById(2L)).thenReturn(Optional.of(assignment));
    when(submissionRepository.existsByStudentIdAndAssignmentId(1L, 2L)).thenReturn(true);

    assertThatThrownBy(() -> submissionService.submit(
            new SubmissionRequest(2L, 1L, "answer")))
            .isInstanceOf(ConflictException.class);

    verify(submissionRepository, never()).save(any());
  }

  @Test
  void grade_throwsValidation_whenScoreExceedsMax() {
    Assignment assignment = Assignment.builder().id(2L).maxScore(100).build();
    Submission submission = Submission.builder().id(5L).assignment(assignment).build();

    when(submissionRepository.findById(5L)).thenReturn(Optional.of(submission));

    assertThatThrownBy(() -> submissionService.grade(5L, new GradeRequest(150, "ok")))
            .isInstanceOf(ValidationException.class);
  }

  @Test
  void grade_savesScoreAndFeedback() {
    Assignment assignment = Assignment.builder().id(2L).maxScore(100).build();
    Submission submission = Submission.builder().id(5L).assignment(assignment).build();

    when(submissionRepository.findById(5L)).thenReturn(Optional.of(submission));
    when(submissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

    var response = submissionService.grade(5L, new GradeRequest(80, "good"));

    assertThat(response.score()).isEqualTo(80);
    assertThat(response.feedback()).isEqualTo("good");
  }
}