package trueLessons.TrueLessons.modules.category;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.category.dto.CategoryRequest;
import trueLessons.TrueLessons.modules.category.dto.CategoryResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CategoryService {

  private final CategoryRepository categoryRepository;

  public CategoryService(CategoryRepository categoryRepository) {
    this.categoryRepository = categoryRepository;
  }

  @Transactional
  public CategoryResponse create(CategoryRequest req) {
    if (categoryRepository.findByName(req.name()).isPresent()) {
      throw new ConflictException("Category " + req.name() + " already exists");
    }
    Category saved = categoryRepository.save(Category.builder().name(req.name()).build());
    return toResponse(saved);
  }

  public List<CategoryResponse> findAll() {
    return categoryRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
  }

  public CategoryResponse findById(Long id) {
    return toResponse(categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category", id)));
  }

  public List<CategoryResponse> search(String part) {
    return categoryRepository.findByNameContainingIgnoreCase(part).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public CategoryResponse update(Long id, CategoryRequest req) {
    Category c = categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category", id));
    c.setName(req.name());
    return toResponse(categoryRepository.save(c));
  }

  @Transactional
  public void delete(Long id) {
    Category c = categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category", id));
    categoryRepository.delete(c);
  }

  private CategoryResponse toResponse(Category c) {
    return new CategoryResponse(c.getId(), c.getName());
  }
}