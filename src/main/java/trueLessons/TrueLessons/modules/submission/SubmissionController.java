package trueLessons.TrueLessons.modules.submission;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.submission.dto.GradeRequest;
import trueLessons.TrueLessons.modules.submission.dto.SubmissionRequest;
import trueLessons.TrueLessons.modules.submission.dto.SubmissionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

  private final SubmissionService submissionService;

  public SubmissionController(SubmissionService submissionService) {
    this.submissionService = submissionService;
  }

  @PostMapping
  public ResponseEntity<SubmissionResponse> submit(@Valid @RequestBody SubmissionRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(submissionService.submit(req));
  }

  @GetMapping("/{id}")
  public SubmissionResponse findById(@PathVariable Long id) {
    return submissionService.findById(id);
  }

  @GetMapping("/by-assignment/{assignmentId}")
  public List<SubmissionResponse> findByAssignment(@PathVariable Long assignmentId) {
    return submissionService.findByAssignment(assignmentId);
  }

  @GetMapping("/by-student/{studentId}")
  public List<SubmissionResponse> findByStudent(@PathVariable Long studentId) {
    return submissionService.findByStudent(studentId);
  }

  @PutMapping("/{id}/grade")
  public SubmissionResponse grade(@PathVariable Long id, @Valid @RequestBody GradeRequest req) {
    return submissionService.grade(id, req);
  }
}