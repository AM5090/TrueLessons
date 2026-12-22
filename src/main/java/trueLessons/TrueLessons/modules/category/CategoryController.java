package trueLessons.TrueLessons.modules.category;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.category.dto.CategoryRequest;
import trueLessons.TrueLessons.modules.category.dto.CategoryResponse;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

  private final CategoryService categoryService;

  public CategoryController(CategoryService categoryService) {
    this.categoryService = categoryService;
  }

  @PostMapping
  public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(req));
  }

  @GetMapping
  public List<CategoryResponse> findAll() {
    return categoryService.findAll();
  }

  @GetMapping("/{id}")
  public CategoryResponse findById(@PathVariable Long id) {
    return categoryService.findById(id);
  }

  @GetMapping("/search")
  public List<CategoryResponse> search(@RequestParam String part) {
    return categoryService.search(part);
  }

  @PutMapping("/{id}")
  public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) {
    return categoryService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    categoryService.delete(id);
  }
}