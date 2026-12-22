package trueLessons.TrueLessons.modules.coursereview;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.coursereview.dto.CourseReviewRequest;
import trueLessons.TrueLessons.modules.coursereview.dto.CourseReviewResponse;

import java.util.List;

@RestController
@RequestMapping("/api/course-reviews")
public class CourseReviewController {

  private final CourseReviewService courseReviewService;

  public CourseReviewController(CourseReviewService courseReviewService) {
    this.courseReviewService = courseReviewService;
  }

  @PostMapping
  public ResponseEntity<CourseReviewResponse> create(@Valid @RequestBody CourseReviewRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(courseReviewService.create(req));
  }

  @GetMapping("/by-course/{courseId}")
  public List<CourseReviewResponse> findByCourse(@PathVariable Long courseId) {
    return courseReviewService.findByCourse(courseId);
  }

  @GetMapping("/by-student/{studentId}")
  public List<CourseReviewResponse> findByStudent(@PathVariable Long studentId) {
    return courseReviewService.findByStudent(studentId);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    courseReviewService.delete(id);
  }
}