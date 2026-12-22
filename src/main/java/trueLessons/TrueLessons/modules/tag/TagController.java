package trueLessons.TrueLessons.modules.tag;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.tag.dto.TagRequest;
import trueLessons.TrueLessons.modules.tag.dto.TagResponse;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagController {

  private final TagService tagService;

  public TagController(TagService tagService) {
    this.tagService = tagService;
  }

  @PostMapping
  public ResponseEntity<TagResponse> create(@Valid @RequestBody TagRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(tagService.create(req));
  }

  @GetMapping
  public List<TagResponse> findAll() {
    return tagService.findAll();
  }

  @GetMapping("/{id}")
  public TagResponse findById(@PathVariable Long id) {
    return tagService.findById(id);
  }

  @GetMapping("/search")
  public List<TagResponse> search(@RequestParam String part) {
    return tagService.search(part);
  }

  @PutMapping("/{id}")
  public TagResponse update(@PathVariable Long id, @Valid @RequestBody TagRequest req) {
    return tagService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    tagService.delete(id);
  }
}