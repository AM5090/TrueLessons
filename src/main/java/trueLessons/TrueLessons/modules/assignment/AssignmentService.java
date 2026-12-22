package trueLessons.TrueLessons.modules.assignment;

import trueLessons.TrueLessons.modules.submission.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.assignment.dto.AssignmentRequest;
import trueLessons.TrueLessons.modules.assignment.dto.AssignmentResponse;
import trueLessons.TrueLessons.modules.lesson.Lesson;
import trueLessons.TrueLessons.modules.lesson.LessonRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AssignmentService {

  private final AssignmentRepository assignmentRepository;
  private final SubmissionRepository submissionRepository;
  private final LessonRepository lessonRepository;

  public AssignmentService(AssignmentRepository assignmentRepository,
                           LessonRepository lessonRepository,
                           SubmissionRepository submissionRepository) {
    this.assignmentRepository = assignmentRepository;
    this.lessonRepository = lessonRepository;
    this.submissionRepository = submissionRepository;
  }

  @Transactional
  public AssignmentResponse create(AssignmentRequest req) {
    Lesson lesson = lessonRepository.findById(req.lessonId())
            .orElseThrow(() -> new NotFoundException("Lesson", req.lessonId()));

    Assignment assignment = Assignment.builder()
            .lesson(lesson)
            .title(req.title())
            .description(req.description())
            .dueDate(req.dueDate())
            .maxScore(req.maxScore() != null ? req.maxScore() : 100)
            .build();

    return toResponse(assignmentRepository.save(assignment));
  }

  public List<AssignmentResponse> findAll() {
    return assignmentRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  public AssignmentResponse findById(Long id) {
    Assignment a = assignmentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Assignment", id));
    return toResponse(a);
  }

  public List<AssignmentResponse> findByLesson(Long lessonId) {
    if (!lessonRepository.existsById(lessonId)) {
      throw new NotFoundException("Lesson", lessonId);
    }
    return assignmentRepository.findByLessonId(lessonId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  @Transactional
  public AssignmentResponse update(Long id, AssignmentRequest req) {
    Assignment a = assignmentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Assignment", id));

    a.setTitle(req.title());
    a.setDescription(req.description());
    a.setDueDate(req.dueDate());
    if (req.maxScore() != null) {
      a.setMaxScore(req.maxScore());
    }

    return toResponse(assignmentRepository.save(a));
  }

  @Transactional
  public void delete(Long id) {
    Assignment a = assignmentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Assignment", id));
    if (!submissionRepository.findByAssignmentId(id).isEmpty()) {
      throw new ConflictException(
              "Assignment " + id + " has submissions and cannot be deleted");
    }

    assignmentRepository.delete(a);
  }

  private AssignmentResponse toResponse(Assignment a) {
    return new AssignmentResponse(
            a.getId(),
            a.getLesson() != null ? a.getLesson().getId() : null,
            a.getTitle(),
            a.getDescription(),
            a.getDueDate(),
            a.getMaxScore()
    );
  }
}