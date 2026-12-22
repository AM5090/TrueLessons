package trueLessons.TrueLessons.modules.enrollment;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.enrollment.dto.EnrollmentRequest;
import trueLessons.TrueLessons.modules.enrollment.dto.EnrollmentResponse;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

  private final EnrollmentService enrollmentService;

  public EnrollmentController(EnrollmentService enrollmentService) {
    this.enrollmentService = enrollmentService;
  }

  @PostMapping
  public ResponseEntity<EnrollmentResponse> enroll(@Valid @RequestBody EnrollmentRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(req));
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void unenroll(@RequestParam Long userId, @RequestParam Long courseId) {
    enrollmentService.unenroll(userId, courseId);
  }

  @GetMapping("/by-course/{courseId}")
  public List<EnrollmentResponse> findByCourse(@PathVariable Long courseId) {
    return enrollmentService.findByCourse(courseId);
  }

  @GetMapping("/by-user/{userId}")
  public List<EnrollmentResponse> findByUser(@PathVariable Long userId) {
    return enrollmentService.findByUser(userId);
  }

  @PatchMapping("/{id}/status")
  public EnrollmentResponse updateStatus(@PathVariable Long id,
                                         @RequestParam Enrollment.Status status) {
    return enrollmentService.updateStatus(id, status);
  }
}