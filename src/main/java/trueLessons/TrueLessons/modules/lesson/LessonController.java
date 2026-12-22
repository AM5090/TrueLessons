package trueLessons.TrueLessons.modules.lesson;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.lesson.dto.LessonRequest;
import trueLessons.TrueLessons.modules.lesson.dto.LessonResponse;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

  private final LessonService lessonService;

  public LessonController(LessonService lessonService) {
    this.lessonService = lessonService;
  }

  @PostMapping
  public ResponseEntity<LessonResponse> create(@Valid @RequestBody LessonRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.create(req));
  }

  @GetMapping
  public List<LessonResponse> findAll() {
    return lessonService.findAll();
  }

  @GetMapping("/{id}")
  public LessonResponse findById(@PathVariable Long id) {
    return lessonService.findById(id);
  }

  @GetMapping("/by-module/{moduleId}")
  public List<LessonResponse> findByModule(@PathVariable Long moduleId) {
    return lessonService.findByModule(moduleId);
  }

  @PutMapping("/{id}")
  public LessonResponse update(@PathVariable Long id, @Valid @RequestBody LessonRequest req) {
    return lessonService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    lessonService.delete(id);
  }
}