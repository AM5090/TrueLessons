package trueLessons.TrueLessons.modules.assignment;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.assignment.dto.AssignmentRequest;
import trueLessons.TrueLessons.modules.assignment.dto.AssignmentResponse;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

  private final AssignmentService assignmentService;

  public AssignmentController(AssignmentService assignmentService) {
    this.assignmentService = assignmentService;
  }

  @PostMapping
  public ResponseEntity<AssignmentResponse> create(@Valid @RequestBody AssignmentRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.create(req));
  }

  @GetMapping
  public List<AssignmentResponse> findAll() {
    return assignmentService.findAll();
  }

  @GetMapping("/{id}")
  public AssignmentResponse findById(@PathVariable Long id) {
    return assignmentService.findById(id);
  }

  @GetMapping("/by-lesson/{lessonId}")
  public List<AssignmentResponse> findByLesson(@PathVariable Long lessonId) {
    return assignmentService.findByLesson(lessonId);
  }

  @PutMapping("/{id}")
  public AssignmentResponse update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest req) {
    return assignmentService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    assignmentService.delete(id);
  }
}