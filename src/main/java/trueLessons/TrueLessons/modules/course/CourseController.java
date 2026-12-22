package trueLessons.TrueLessons.modules.course;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.course.dto.CourseRequest;
import trueLessons.TrueLessons.modules.course.dto.CourseResponse;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

  private final CourseService courseService;

  public CourseController(CourseService courseService) {
    this.courseService = courseService;
  }

  @PostMapping
  public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(courseService.create(req));
  }

  @GetMapping
  public List<CourseResponse> findAll() {
    return courseService.findAll();
  }

  @GetMapping("/{id}")
  public CourseResponse findById(@PathVariable Long id) {
    return courseService.findById(id);
  }

  @GetMapping("/{id}/structure")
  public CourseResponse findWithStructure(@PathVariable Long id) {
    return courseService.findWithStructure(id);
  }

  @PutMapping("/{id}")
  public CourseResponse update(@PathVariable Long id, @Valid @RequestBody CourseRequest req) {
    return courseService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    courseService.delete(id);
  }
}