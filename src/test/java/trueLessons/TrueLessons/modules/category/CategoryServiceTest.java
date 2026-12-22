package trueLessons.TrueLessons.modules.category;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.category.dto.CategoryRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

  @Mock CategoryRepository categoryRepository;
  @InjectMocks CategoryService categoryService;

  @Test
  void create_throwsConflict_whenNameExists() {
    when(categoryRepository.findByName("Java")).thenReturn(Optional.of(
            Category.builder().id(1L).name("Java").build()));

    assertThatThrownBy(() -> categoryService.create(new CategoryRequest("Java")))
            .isInstanceOf(ConflictException.class);
    verify(categoryRepository, never()).save(any());
  }

  @Test
  void findById_throwsNotFound() {
    when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> categoryService.findById(1L))
            .isInstanceOf(NotFoundException.class);
  }
}