package trueLessons.TrueLessons.modules.module;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.module.dto.ModuleRequest;
import trueLessons.TrueLessons.modules.module.dto.ModuleResponse;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {

  private final ModuleService moduleService;

  public ModuleController(ModuleService moduleService) {
    this.moduleService = moduleService;
  }

  @PostMapping
  public ResponseEntity<ModuleResponse> create(@Valid @RequestBody ModuleRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(moduleService.create(req));
  }

  @GetMapping
  public List<ModuleResponse> findAll() {
    return moduleService.findAll();
  }

  @GetMapping("/{id}")
  public ModuleResponse findById(@PathVariable Long id) {
    return moduleService.findById(id);
  }

  @GetMapping("/by-course/{courseId}")
  public List<ModuleResponse> findByCourse(@PathVariable Long courseId) {
    return moduleService.findByCourse(courseId);
  }

  @PutMapping("/{id}")
  public ModuleResponse update(@PathVariable Long id, @Valid @RequestBody ModuleRequest req) {
    return moduleService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    moduleService.delete(id);
  }
}