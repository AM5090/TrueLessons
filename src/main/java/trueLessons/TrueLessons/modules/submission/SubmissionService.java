package trueLessons.TrueLessons.modules.submission;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.common.exception.ValidationException;
import trueLessons.TrueLessons.modules.assignment.Assignment;
import trueLessons.TrueLessons.modules.assignment.AssignmentRepository;
import trueLessons.TrueLessons.modules.submission.dto.GradeRequest;
import trueLessons.TrueLessons.modules.submission.dto.SubmissionRequest;
import trueLessons.TrueLessons.modules.submission.dto.SubmissionResponse;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SubmissionService {

  private final SubmissionRepository submissionRepository;
  private final AssignmentRepository assignmentRepository;
  private final UserRepository userRepository;

  public SubmissionService(SubmissionRepository submissionRepository,
                           AssignmentRepository assignmentRepository,
                           UserRepository userRepository) {
    this.submissionRepository = submissionRepository;
    this.assignmentRepository = assignmentRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public SubmissionResponse submit(SubmissionRequest req) {
    User student = userRepository.findById(req.studentId())
            .orElseThrow(() -> new NotFoundException("User", req.studentId()));
    if (student.getRole() != User.Role.STUDENT) {
      throw new ValidationException("User " + req.studentId() + " is not a STUDENT");
    }

    Assignment assignment = assignmentRepository.findById(req.assignmentId())
            .orElseThrow(() -> new NotFoundException("Assignment", req.assignmentId()));

    if (submissionRepository.existsByStudentIdAndAssignmentId(req.studentId(), req.assignmentId())) {
      throw new ConflictException("Student " + req.studentId()
              + " already submitted assignment " + req.assignmentId());
    }

    Submission submission = Submission.builder()
            .assignment(assignment)
            .student(student)
            .content(req.content())
            .submittedAt(LocalDateTime.now())
            .build();

    return toResponse(submissionRepository.save(submission));
  }

  public List<SubmissionResponse> findByAssignment(Long assignmentId) {
    if (!assignmentRepository.existsById(assignmentId)) {
      throw new NotFoundException("Assignment", assignmentId);
    }
    return submissionRepository.findByAssignmentWithStudents(assignmentId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  public List<SubmissionResponse> findByStudent(Long studentId) {
    if (!userRepository.existsById(studentId)) {
      throw new NotFoundException("User", studentId);
    }
    return submissionRepository.findByStudentId(studentId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  public SubmissionResponse findById(Long id) {
    Submission s = submissionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Submission", id));
    return toResponse(s);
  }

  @Transactional
  public SubmissionResponse grade(Long submissionId, GradeRequest req) {
    Submission submission = submissionRepository.findById(submissionId)
            .orElseThrow(() -> new NotFoundException("Submission", submissionId));

    Integer maxScore = submission.getAssignment() != null
            ? submission.getAssignment().getMaxScore() : null;
    if (maxScore != null && req.score() > maxScore) {
      throw new ValidationException(
              "Score " + req.score() + " exceeds maxScore " + maxScore);
    }

    submission.setScore(req.score());
    submission.setFeedback(req.feedback());
    return toResponse(submissionRepository.save(submission));
  }

  private SubmissionResponse toResponse(Submission s) {
    return new SubmissionResponse(
            s.getId(),
            s.getAssignment() != null ? s.getAssignment().getId() : null,
            s.getStudent() != null ? s.getStudent().getId() : null,
            s.getStudent() != null ? s.getStudent().getName() : null,
            s.getSubmittedAt(),
            s.getContent(),
            s.getScore(),
            s.getFeedback()
    );
  }
}